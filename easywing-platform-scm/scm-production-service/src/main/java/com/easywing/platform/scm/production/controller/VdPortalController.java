package com.easywing.platform.scm.production.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.service.OrderAllotService;
import com.easywing.platform.scm.production.service.VdScopeResolver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 供应商协同门户 控制器（移植自原 {@code Areas/VD} 的 25 个功能页）
 * <p>
 * 原系统门户的关键在于**数据范围隔离**：所有列表 SQL 末尾统一调
 * {@code base.Sql.Where_Vd()}，即自动追加 {@code VdId = 当前登录用户.VdId}。
 * 本控制器用 {@link VdScopeResolver} 复现该机制：
 * <ul>
 *   <li>列表接口一律带 {@code vdId} 条件，供应商只能看到自己的数据</li>
 *   <li>写操作（确认/取消）先 {@code assertOwnedByCurrentVd} 校验归属，防改 Id 越权</li>
 * </ul>
 * 门户中的报表（生产进度/入库/延期/FOB 等）复用报表引擎，
 * 通过 {@code vdId} 参数限定数据范围。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/vd-portal")
@Tag(name = "供应商协同门户")
public class VdPortalController {

    private final VdScopeResolver scope;
    private final OrderAllotService orderAllotService;
    private final NamedParameterJdbcTemplate namedJdbc;
    private final com.easywing.platform.scm.production.service.PortalOrderNumGenerator orderNumGenerator;

    public VdPortalController(VdScopeResolver scope, OrderAllotService orderAllotService,
                              JdbcTemplate jdbcTemplate,
                              com.easywing.platform.scm.production.service.PortalOrderNumGenerator orderNumGenerator) {
        this.scope = scope;
        this.orderAllotService = orderAllotService;
        this.namedJdbc = new NamedParameterJdbcTemplate(jdbcTemplate);
        this.orderNumGenerator = orderNumGenerator;
        this.jdbc = jdbcTemplate;
    }

    /** 部分校验需要直接查库存/仓库等表 */
    private final JdbcTemplate jdbc;

    /**
     * 门户首页概览：当前供应商的订单数、待确认数、生产中等关键指标。
     */
    @GetMapping("/overview")
    @Operation(summary = "门户概览（当前供应商）")
    public Result<Map<String, Object>> overview() {
        String vdId = scope.requireVdId();
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("vdId", vdId);
        out.put("orderCount", scalar("""
                SELECT COUNT(*) FROM PDC_OrderAllot WHERE VdId = :vdId
                """, p));
        out.put("unconfirmedCount", scalar("""
                SELECT COUNT(*) FROM PDC_OrderAllot
                WHERE VdId = :vdId AND IFNULL(IsVdConfirm, 0) = 0
                """, p));
        out.put("producingCount", scalar("""
                SELECT COUNT(DISTINCT ph.OrderNum) FROM PO_ProductHeader ph
                JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                WHERE oa.VdId = :vdId AND ph.OrderStatus = 1
                """, p));
        out.put("pendingStorageCount", scalar("""
                SELECT COUNT(*) FROM PDC_ReserveStorageHeader h
                JOIN PO_ProductHeader ph ON ph.OrderNum = h.OrderNum
                JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                WHERE oa.VdId = :vdId
                """, p));
        return Result.ok(out);
    }

    /**
     * 大货订单列表（原 {@code VD/PdcOrder/_Data}）。
     * <p>只返回当前供应商被分配的订单，含确认状态。
     */
    @GetMapping("/orders")
    @Operation(summary = "大货订单（当前供应商）")
    public Result<Map<String, Object>> orders(
            @RequestParam(required = false) String orderNum,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);

        String where = """
                  FROM PDC_OrderAllot oa
                  JOIN PO_ProductHeader ph ON ph.OrderNum = oa.OrderNum
                  LEFT JOIN VD_Vendor v ON v.Id = oa.VdId
                 WHERE oa.VdId = :vdId
                """;
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        if (StringUtils.hasText(orderNum)) {
            where += " AND ph.OrderNum LIKE :orderNum\n";
            p.addValue("orderNum", "%" + orderNum + "%");
        }
        if (orderStatus != null) {
            where += " AND ph.OrderStatus = :orderStatus\n";
            p.addValue("orderStatus", orderStatus);
        }

        Long total = namedJdbc.queryForObject("SELECT COUNT(*)" + where, p, Long.class);

        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT ph.OrderNum AS orderNum,
                       ph.OrderCategory AS orderCategory,
                       ph.OrderStatus AS orderStatus,
                       ph.PoQtyTotal AS poQtyTotal,
                       ph.SkcCountTotal AS skcCount,
                       ph.ReqStorageDateMin AS reqStorageDateMin,
                       ph.ReqStorageDateMax AS reqStorageDateMax,
                       ph.Merchandiser AS merchandiser,
                       oa.Id AS allotId,
                       oa.ProcessCatagory AS processCatagory,
                       IFNULL(oa.IsVdConfirm, 0) AS isVdConfirm,
                       oa.VdConfirmUser AS vdConfirmUser,
                       oa.VdConfirmDate AS vdConfirmDate,
                       IFNULL(oa.IsVdConfirmFirst, 0) AS isVdConfirmFirst,
                       oa.VdConfirmDateFirst AS vdConfirmDateFirst,
                       ph.CreateDate AS poDate
                """ + where + " ORDER BY ph.CreateDate DESC LIMIT :limit OFFSET :offset", p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /**
     * 订单明细行（原 {@code VD/PdcOrder/GetOrderInfo}）：按制单号看款号与数量。
     */
    @GetMapping("/orders/{orderNum}/lines")
    @Operation(summary = "订单明细（当前供应商）")
    public Result<List<Map<String, Object>>> orderLines(@PathVariable String orderNum) {
        String vdId = scope.requireVdId();
        assertOrderOwnedByVd(orderNum, vdId);
        return Result.ok(namedJdbc.queryForList("""
                SELECT pl.LineId AS lineId,
                       sk.ItemSkc AS itemSkc,
                       sk.ItemSpu AS itemSpu,
                       sk.ItemName AS itemName,
                       c.Name AS colorName,
                       pl.Qty_XS AS qtyXS, pl.Qty_S AS qtyS, pl.Qty_M AS qtyM,
                       pl.Qty_L AS qtyL, pl.Qty_XL AS qtyXL, pl.Qty_XXL AS qtyXXL,
                       pl.Qty_XXXL AS qtyXXXL, pl.Qty_XXXXL AS qtyXXXXL, pl.Qty_XXXXXL AS qtyXXXXXL,
                       pl.Qty_FreeSize AS qtyFreeSize, pl.Qty_Total AS qtyTotal,
                       pl.PoStatus AS poStatus,
                       pl.NewReqStorageDate AS reqStorageDate
                  FROM PO_ProductLine pl
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                  LEFT JOIN DS_ItemSkc sk ON sk.Id = pl.ItemSkcId
                  LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
                 WHERE ph.OrderNum = :orderNum
                 ORDER BY sk.ItemSkc
                """, new MapSqlParameterSource("orderNum", orderNum)));
    }

    /**
     * 供应商确认收单（原 {@code VD/PdcOrder/ConfirmOrder} operType=1）。
     */
    @PostMapping("/orders/{allotId}/confirm")
    @Operation(summary = "确认收单")
    public Result<Map<String, Object>> confirm(@PathVariable String allotId) {
        String vdId = scope.requireVdId();
        assertAllotOwnedByVd(allotId, vdId);
        orderAllotService.vdConfirm(allotId, currentUserName());
        return Result.ok(orderConfirmState(allotId));
    }

    /**
     * 供应商取消确认（原 {@code VD/PdcOrder/ConfirmOrder} operType=0）。
     */
    @PostMapping("/orders/{allotId}/unconfirm")
    @Operation(summary = "取消确认收单")
    public Result<Map<String, Object>> unconfirm(@PathVariable String allotId) {
        String vdId = scope.requireVdId();
        assertAllotOwnedByVd(allotId, vdId);
        orderAllotService.vdUnconfirm(allotId);
        return Result.ok(orderConfirmState(allotId));
    }

    // ==================== 内部工具 ====================

    private long scalar(String sql, MapSqlParameterSource p) {
        Long v = namedJdbc.queryForObject(sql, p, Long.class);
        return v == null ? 0L : v;
    }

    /** 校验订单属于当前供应商 */
    private void assertOrderOwnedByVd(String orderNum, String vdId) {
        Integer n = namedJdbc.queryForObject("""
                SELECT COUNT(*) FROM PDC_OrderAllot WHERE OrderNum = :orderNum AND VdId = :vdId
                """, new MapSqlParameterSource("orderNum", orderNum).addValue("vdId", vdId), Integer.class);
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该订单分配给您的数据: " + orderNum);
        }
    }

    /** 校验分配单属于当前供应商（防按 allotId 越权） */
    private void assertAllotOwnedByVd(String allotId, String vdId) {
        String owner = namedJdbc.queryForObject("""
                SELECT VdId FROM PDC_OrderAllot WHERE Id = :id
                """, new MapSqlParameterSource("id", allotId), String.class);
        scope.assertOwnedByCurrentVd(owner);
    }

    private String currentUserName() {
        var auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        return auth == null || auth.getName() == null ? "供应商" : auth.getName();
    }

    private Map<String, Object> orderConfirmState(String allotId) {
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> row = namedJdbc.queryForMap("""
                SELECT IFNULL(IsVdConfirm,0) AS isVdConfirm,
                       VdConfirmUser AS vdConfirmUser,
                       VdConfirmDate AS vdConfirmDate
                FROM PDC_OrderAllot WHERE Id = :id
                """, new MapSqlParameterSource("id", allotId));
        out.put("allotId", allotId);
        out.put("isVdConfirm", Boolean.TRUE.equals(toBool(row.get("isVdConfirm"))) || "1".equals(String.valueOf(row.get("isVdConfirm"))));
        out.put("isVdConfirmText", (Boolean.TRUE.equals(toBool(row.get("isVdConfirm"))) || "1".equals(String.valueOf(row.get("isVdConfirm")))) ? "是" : "否");
        out.put("vdConfirmUser", row.get("vdConfirmUser"));
        out.put("vdConfirmDate", row.get("vdConfirmDate"));
        return out;
    }

    private static Boolean toBool(Object v) {
        if (v instanceof Boolean b) {
            return b;
        }
        if (v instanceof Number n) {
            return n.intValue() != 0;
        }
        return null;
    }

    // ==================== 成品入库预约（原 VD/PdcReserveStorage） ====================

    /**
     * 预约入库单列表（原 {@code VD/PdcReserveStorage/_Data}）。
     * <p>原系统用 {@code Where_Vd()} 按供应商过滤，这里通过关联订单的分配记录限定。
     */
    @GetMapping("/reserve-storages")
    @Operation(summary = "成品入库预约单（当前供应商）")
    public Result<Map<String, Object>> reserveStorages(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);

        String where = """
                  FROM PDC_ReserveStorageHeader h
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = h.RelOrderNum
                 WHERE oa.VdId = :vdId
                """;
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        if (StringUtils.hasText(orderNum)) {
            where += " AND (h.OrderNum LIKE :kw OR h.RelOrderNum LIKE :kw)\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*)" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT h.HeadId AS headId,
                       h.OrderNum AS orderNum,
                       h.RelOrderNum AS relOrderNum,
                       h.Remark AS remark,
                       h.QualityCheckRemark AS qualityCheckRemark,
                       h.CreateDate AS createDate,
                       h.CreateBy AS createBy
                """ + where + " ORDER BY h.CreateDate DESC LIMIT :limit OFFSET :offset", p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /**
     * 新增预约入库单（原 {@code VD/PdcReserveStorage/_Add}）。
     * <p>原规则：关联制单号已完成（OrderStatus=2）不可预约；
     * 预约仓库必须存在且启用；单号自动生成（成衣预约类别）。
     */
    @PostMapping("/reserve-storages")
    @Operation(summary = "新增成品入库预约单")
    public Result<Map<String, Object>> createReserveStorage(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String relOrderNum = str(body.get("relOrderNum"));
        if (!StringUtils.hasText(relOrderNum)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联制单号必填");
        }
        // 该制单号必须分配给自己
        assertOrderOwnedByVd(relOrderNum, vdId);

        Integer done = jdbc.queryForObject(
                "SELECT COUNT(*) FROM PO_ProductHeader WHERE OrderNum = ? AND OrderStatus = 2",
                Integer.class, relOrderNum);
        if (done != null && done > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "订单已完成，不能预约入库！");
        }

        String warehouseId = str(body.get("warehouseId"));
        if (!StringUtils.hasText(warehouseId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "预约仓库必填");
        }
        List<Map<String, Object>> wh = jdbc.queryForList(
                "SELECT WarehouseName, IsEnabled FROM MTR_Warehouse WHERE Id = ?", warehouseId);
        if (wh.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到预约仓库！");
        }
        Object enabled = wh.get(0).get("IsEnabled");
        boolean isEnabled = enabled instanceof Boolean b ? b : (enabled instanceof Number n && n.intValue() != 0);
        if (!isEnabled) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "预约仓库【" + wh.get(0).get("WarehouseName") + "】已禁用，无法预约！");
        }

        String headId = java.util.UUID.randomUUID().toString();
        String orderNum = orderNumGenerator.next(
                com.easywing.platform.scm.production.service.PortalOrderNumGenerator.CAT_RESERVE_STORAGE);
        jdbc.update("""
                INSERT INTO PDC_ReserveStorageHeader (HeadId, OrderNum, RelOrderNum, Remark, CreateDate)
                VALUES (?, ?, ?, ?, NOW())
                """, headId, orderNum, relOrderNum, str(body.get("remark")));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("headId", headId);
        out.put("orderNum", orderNum);
        out.put("relOrderNum", relOrderNum);
        return Result.ok(out);
    }

    // ==================== 延期申请（原 VD/PdcDelayApply） ====================

    /**
     * 延期申请列表（当前供应商）。
     */
    @GetMapping("/delay-applies")
    @Operation(summary = "货期延期申请（当前供应商）")
    public Result<Map<String, Object>> delayApplies(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);

        String where = """
                  FROM PDC_DelayApplyHeader h
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = h.RelOrderNum
                 WHERE oa.VdId = :vdId
                """;
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        if (StringUtils.hasText(orderNum)) {
            where += " AND (h.OrderNum LIKE :kw OR h.RelOrderNum LIKE :kw)\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*) " + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT h.HeadId AS headId, h.OrderNum AS orderNum, h.Category AS category,
                       h.RelOrderNum AS relOrderNum, h.DutyDept AS dutyDept, h.DutyUser AS dutyUser,
                       h.AuditStatus AS auditStatus, h.Remark AS remark, h.CreateDate AS createDate
                """ + where + " ORDER BY h.CreateDate DESC LIMIT :limit OFFSET :offset", p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /**
     * 新增延期申请（原 {@code VD/PdcDelayApply/_Add}）。
     * <p>原规则：关联制单号必须存在于生产订单分配；制单已完成不可申请；
     * 单号自动生成，审核状态置 0。
     */
    @PostMapping("/delay-applies")
    @Operation(summary = "新增货期延期申请")
    public Result<Map<String, Object>> createDelayApply(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String relOrderNum = str(body.get("relOrderNum"));
        if (!StringUtils.hasText(relOrderNum)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联制单号必填");
        }
        relOrderNum = relOrderNum.trim();
        assertOrderOwnedByVd(relOrderNum, vdId);

        Integer done = jdbc.queryForObject(
                "SELECT COUNT(*) FROM PO_ProductHeader WHERE OrderNum = ? AND OrderStatus = 2",
                Integer.class, relOrderNum);
        if (done != null && done > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    String.format("您好，制单号为【%s】已是完成状态，不能再做延期申请操作！", relOrderNum));
        }

        String headId = java.util.UUID.randomUUID().toString();
        // 延期申请复用 production 服务的单号类别（Y 前缀），与内部页面一致
        String orderNum = orderNumGenerator.next("Y");
        jdbc.update("""
                INSERT INTO PDC_DelayApplyHeader
                  (HeadId, OrderNum, Category, RelOrderNum, DutyDept, DutyUser, AuditStatus, Remark, CreateDate)
                VALUES (?, ?, '延期申请', ?, ?, ?, 0, ?, NOW())
                """, headId, orderNum, relOrderNum,
                str(body.get("dutyDept")), str(body.get("dutyUser")), str(body.get("remark")));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("headId", headId);
        out.put("orderNum", orderNum);
        out.put("relOrderNum", relOrderNum);
        return Result.ok(out);
    }

    // ==================== 加价（价格变更）申请（原 VD/PdcMarkupApply） ====================

    /**
     * 加价申请列表（当前供应商）。
     */
    @GetMapping("/markup-applies")
    @Operation(summary = "价格变更申请（当前供应商）")
    public Result<Map<String, Object>> markupApplies(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);

        String where = """
                  FROM PDC_MarkupApplyHeader h
                  JOIN PDC_MarkupApplyLine l ON l.HeadId = h.HeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = l.OrderNum
                 WHERE oa.VdId = :vdId
                """;
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        if (StringUtils.hasText(orderNum)) {
            where += " AND l.OrderNum LIKE :kw\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject(
                "SELECT COUNT(DISTINCT h.HeadId) FROM PDC_MarkupApplyHeader h\n"
                        + " JOIN PDC_MarkupApplyLine l ON l.HeadId = h.HeadId\n"
                        + " JOIN PDC_OrderAllot oa ON oa.OrderNum = l.OrderNum\n"
                        + " WHERE oa.VdId = :vdId\n"
                        + (StringUtils.hasText(orderNum) ? " AND l.OrderNum LIKE :kw\n" : ""), p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT h.HeadId AS headId, l.OrderNum AS orderNum, l.OrderCatagory AS orderCatagory,
                       l.VdShortName AS vdShortName, l.OldPrice AS oldPrice, l.NewPrice AS newPrice,
                       l.MarkupReason AS markupReason, l.IsPermanentPrice AS isPermanentPrice,
                       h.CreateDate AS createDate
                """ + where + " ORDER BY h.CreateDate DESC LIMIT :limit OFFSET :offset", p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /**
     * 新增加价申请（原 {@code VD/PdcMarkupApply/_Add}）。
     * <p>原规则：制单行必填且必须存在；**该制单行已有首次入库记录则不可申请**；
     * 同一制单行不可重复申请。
     */
    @PostMapping("/markup-applies")
    @Operation(summary = "新增价格变更申请")
    public Result<Map<String, Object>> createMarkupApply(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String lineId = str(body.get("poProductLineId"));
        if (!StringUtils.hasText(lineId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "制单号不能为空");
        }
        List<Map<String, Object>> line = jdbc.queryForList("""
                SELECT pl.LineId, ph.OrderNum, ph.HeadId, ph.OrderStatus
                FROM PO_ProductLine pl
                JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                WHERE pl.LineId = ?
                """, lineId);
        if (line.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "制单号不存在");
        }
        String poOrderNum = str(line.get(0).get("OrderNum"));
        assertOrderOwnedByVd(poOrderNum, vdId);

        // 已有第一次入库记录 → 不可再改价
        Integer stored = jdbc.queryForObject(
                "SELECT COUNT(*) FROM PDC_StorageOrderLine WHERE PoProductLineId = ?", Integer.class, lineId);
        if (stored != null && stored > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    String.format("制单号为【%s】已有第一次入库记录，不能再操作价格变更申请", poOrderNum));
        }
        // 同一制单行不可重复申请
        Integer dup = jdbc.queryForObject(
                "SELECT COUNT(*) FROM PDC_MarkupApplyHeader WHERE PoProductLineId = ?", Integer.class, lineId);
        if (dup != null && dup > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("制单号【%s】已存在价格变更申请，不可重复添加！", poOrderNum));
        }

        String headId = java.util.UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO PDC_MarkupApplyHeader (HeadId, PoProductLineId, Remark, CreateDate)
                VALUES (?, ?, ?, NOW())
                """, headId, lineId, str(body.get("remark")));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("headId", headId);
        out.put("poProductLineId", lineId);
        return Result.ok(out);
    }

    // ==================== 物料领用（原 VD/MtrTakeMtr） ====================

    /**
     * 领料单列表（当前供应商）。
     * <p>领料单在新增时就写入 {@code VdId}，故直接按该字段过滤。
     */
    @GetMapping("/take-mtrs")
    @Operation(summary = "物料领用单（当前供应商）")
    public Result<Map<String, Object>> takeMtrs(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);

        String where = " FROM MTR_TakeMtrHeader h WHERE h.VdId = :vdId\n";
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        if (StringUtils.hasText(orderNum)) {
            where += " AND (h.OrderNum LIKE :kw OR h.RelOrderNum LIKE :kw)\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*)" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT h.HeadId AS headId, h.OrderNum AS orderNum, h.OrderCatagory AS orderCatagory,
                       h.RelOrderNum AS relOrderNum, h.ItemSpu AS itemSpu, h.TakeUser AS takeUser,
                       h.TakeCatagory AS takeCatagory, h.Remark AS remark, h.CreateDate AS createDate
                """ + where + " ORDER BY h.CreateDate DESC LIMIT :limit OFFSET :offset", p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /**
     * 新增领料单（原 {@code VD/MtrTakeMtr/_Add}）。
     * <p>原规则：款号（ItemSpu）必须对应已存在的 SKC 或设计款号；
     * **单号自动生成；VdId 强制取当前登录供应商**（这是范围隔离的根）。
     */
    @PostMapping("/take-mtrs")
    @Operation(summary = "新增物料领用单")
    public Result<Map<String, Object>> createTakeMtr(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String itemSpu = str(body.get("itemSpu"));
        if (StringUtils.hasText(itemSpu)) {
            Integer n = jdbc.queryForObject("""
                    SELECT (SELECT COUNT(*) FROM DS_ItemSkc WHERE ItemSpu = ?)
                         + (SELECT COUNT(*) FROM DS_Design WHERE DesignCode = ?)
                    """, Integer.class, itemSpu, itemSpu);
            if (n == null || n == 0) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                        "您输入的款号不存在,请确认后再填写！");
            }
        }
        String headId = java.util.UUID.randomUUID().toString();
        String orderNum = orderNumGenerator.next(
                com.easywing.platform.scm.production.service.PortalOrderNumGenerator.CAT_TAKE_MTR);
        jdbc.update("""
                INSERT INTO MTR_TakeMtrHeader
                  (HeadId, VdId, OrderNum, OrderCatagory, RelOrderNum, ItemSpu, TakeUser, TakeCatagory, Remark, CreateDate)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())
                """, headId, vdId, orderNum,
                str(body.get("orderCatagory")), str(body.get("relOrderNum")), itemSpu,
                str(body.get("takeUser")), str(body.get("takeCatagory")), str(body.get("remark")));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("headId", headId);
        out.put("orderNum", orderNum);
        out.put("vdId", vdId);
        return Result.ok(out);
    }

    /** 安全取字符串（null → null） */
    private static String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    // ==================== 门户报表（原 Areas/VD 报表类） ====================

    /** 门户可用报表清单 */
    private static final java.util.Map<String, String> PORTAL_REPORTS = new java.util.LinkedHashMap<>() {{
        put("VD_PDC_SCH", "生产进度报表");
        put("VD_STORAGE_ORDER", "成品入库明细");
        put("VD_PDC_RTQ", "入库预约+收货+检验");
        put("VD_STORAGE_RETURN", "入库前退货");
        put("VD_FOB_ORDER", "FOB采购单");
    }};

    /**
     * 门户报表清单（供前端动态渲染菜单）。
     */
    @GetMapping("/reports")
    @Operation(summary = "门户可用报表清单")
    public Result<List<Map<String, Object>>> reports() {
        scope.requireVdId();
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        PORTAL_REPORTS.forEach((code, name) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("defCode", code);
            m.put("defName", name);
            list.add(m);
        });
        return Result.ok(list);
    }

    /**
     * 执行门户报表。
     * <p><b>关键</b>：{@code vdId} 一律由后端从登录身份解析并强制覆盖，
     * 忽略前端传入值——否则前端改个参数就能看别家数据。
     */
    @GetMapping("/reports/{defCode}/data")
    @Operation(summary = "执行门户报表（自动限定当前供应商）")
    public Result<Map<String, Object>> reportData(
            @PathVariable String defCode,
            @RequestParam Map<String, Object> params,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        String vdId = scope.requireVdId();
        if (!PORTAL_REPORTS.containsKey(defCode)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "门户报表不存在: " + defCode);
        }
        // 读取报表定义
        List<Map<String, Object>> defs = jdbc.queryForList(
                "SELECT SqlText, ParamSchema, ColumnSchema, DefaultSort FROM Rpt_Definition WHERE DefCode = ? AND Enabled = 1",
                defCode);
        if (defs.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表未注册或已停用: " + defCode);
        }
        String sqlText = String.valueOf(defs.get(0).get("SqlText"));

        MapSqlParameterSource p = new MapSqlParameterSource();
        p.addValue("vdId", vdId); // 强制覆盖，忽略前端传值
        for (String key : List.of("orderNum", "dateFrom", "dateTo")) {
            Object v = params == null ? null : params.get(key);
            if (v instanceof String sv && sv.isBlank()) {
                v = null;
            }
            p.addValue(key, v);
        }

        int safeSize = size <= 0 ? 50 : Math.min(size, 500);
        int safePage = Math.max(page, 1);
        String base = sqlText.trim();
        while (base.endsWith(";")) {
            base = base.substring(0, base.length() - 1).trim();
        }

        Integer total = namedJdbc.queryForObject("SELECT COUNT(*) FROM (" + base + ") t", p, Integer.class);
        p.addValue("__limit", safeSize);
        p.addValue("__offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList(
                "SELECT * FROM (" + base + ") t LIMIT :__limit OFFSET :__offset", p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("defCode", defCode);
        out.put("defName", PORTAL_REPORTS.get(defCode));
        out.put("records", records);
        out.put("total", total == null ? 0 : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /**
     * 导出门户报表 CSV（UTF-8 BOM）。
     */
    @GetMapping("/reports/{defCode}/export")
    @Operation(summary = "导出门户报表 CSV")
    public org.springframework.http.ResponseEntity<byte[]> reportExport(
            @PathVariable String defCode,
            @RequestParam Map<String, Object> params) {
        String vdId = scope.requireVdId();
        if (!PORTAL_REPORTS.containsKey(defCode)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "门户报表不存在: " + defCode);
        }
        List<Map<String, Object>> defs = jdbc.queryForList(
                "SELECT SqlText FROM Rpt_Definition WHERE DefCode = ? AND Enabled = 1", defCode);
        if (defs.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表未注册或已停用: " + defCode);
        }
        String sqlText = String.valueOf(defs.get(0).get("SqlText")).trim();
        while (sqlText.endsWith(";")) {
            sqlText = sqlText.substring(0, sqlText.length() - 1).trim();
        }
        MapSqlParameterSource p = new MapSqlParameterSource();
        p.addValue("vdId", vdId);
        for (String key : List.of("orderNum", "dateFrom", "dateTo")) {
            Object v = params == null ? null : params.get(key);
            if (v instanceof String sv && sv.isBlank()) {
                v = null;
            }
            p.addValue(key, v);
        }
        p.addValue("__limit", 50000);
        List<Map<String, Object>> rows = namedJdbc.queryForList(
                "SELECT * FROM (" + sqlText + ") t LIMIT :__limit", p);

        StringBuilder sb = new StringBuilder();
        if (!rows.isEmpty()) {
            sb.append(String.join(",", rows.get(0).keySet())).append("\n");
            for (Map<String, Object> r : rows) {
                List<String> cells = new java.util.ArrayList<>();
                for (Object v : r.values()) {
                    String cell = v == null ? "" : String.valueOf(v);
                    if (cell.contains(",") || cell.contains("\"") || cell.contains("\n")) {
                        cell = "\"" + cell.replace("\"", "\"\"") + "\"";
                    }
                    cells.add(cell);
                }
                sb.append(String.join(",", cells)).append("\n");
            }
        }
        byte[] body = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] outBytes = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, outBytes, 0, bom.length);
        System.arraycopy(body, 0, outBytes, bom.length, body.length);
        String filename = java.net.URLEncoder.encode(defCode + ".csv", java.nio.charset.StandardCharsets.UTF_8);
        return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + filename)
                .contentType(new org.springframework.http.MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                .body(outBytes);
    }

    // ==================== 样衣协同（原 VD/SampleCut、SamplePaper、SampleSecProcess、SampleTailor） ====================

    /** 样衣工序定义：process path -> 表名 / 完成日期列映射由各方法显式写出，避免动态表名拼接 */
    private record SampleKind(String key, String table, String idAlias, String completeColumn) {}

    private static final SampleKind SAMPLE_CUT = new SampleKind("cut", "DS_SampleCut", "sampleCutId", "CutCompleteDate");
    private static final SampleKind SAMPLE_PAPER = new SampleKind("paper", "DS_SamplePaper", "samplePaperId", "CompleteDate");
    private static final SampleKind SAMPLE_SEC = new SampleKind("sec-process", "DS_SampleSecProcess", "sampleSecProcessId", "CompleteDate");
    private static final SampleKind SAMPLE_TAILOR = new SampleKind("tailor", "DS_SampleTailor", "sampleTailorId", "CompleteDate");

    /**
     * 样衣任务列表：只看 DevelopVdId = 当前供应商 且 DevelopType='外部开发' 的样衣工单，
     * 并 LEFT JOIN 对应工序记录（未填报时工序字段为空，便于供应商新建）。
     */
    @GetMapping("/sample-tasks")
    @Operation(summary = "样衣协同任务列表（当前供应商）")
    public Result<Map<String, Object>> sampleTasks(
            @RequestParam(defaultValue = "cut") String kind,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        SampleKind k = sampleKind(kind);
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);

        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        String where = " WHERE so.DevelopVdId = :vdId AND so.DevelopType = '外部开发'\n";
        if (StringUtils.hasText(keyword)) {
            where += " AND (so.OrderNum LIKE :kw OR ds.DesignCode LIKE :kw OR ds.ItemSpu LIKE :kw)\n";
            p.addValue("kw", "%" + keyword + "%");
        }
        Long total = namedJdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_SampleOrder so LEFT JOIN DS_Design ds ON ds.Id = so.DsId "
                        + "LEFT JOIN " + k.table() + " x ON x.SampleOrderId = so.Id" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);

        String procSelect;
        String procOrder = "x.CreateDate DESC";
        switch (k.key()) {
            case "cut" -> procSelect = """
                    x.Id AS sampleCutId, x.MtrCompleteDate AS mtrCompleteDate,
                    x.DosingCompleteDate AS dosingCompleteDate, x.DosingUser AS dosingUser,
                    x.CutUser AS cutUser, x.CutNum AS cutNum, x.DelayReason AS delayReason,
                    x.CutCompleteDate AS cutCompleteDate, x.CutRemark AS cutRemark,
                    IFNULL(x.ComleteStatus, 0) AS comleteStatus
                    """;
            case "paper" -> procSelect = """
                    x.Id AS samplePaperId, x.ReceiveLayoutDate AS receiveLayoutDate,
                    x.PaperUser AS paperUser, x.PaperCategory AS paperCategory, x.PaperNum AS paperNum,
                    x.PaparCoefficient AS paparCoefficient, x.CompleteDate AS completeDate,
                    x.PaperRemark AS paperRemark, IFNULL(x.ComleteStatus, 0) AS comleteStatus
                    """;
            case "tailor" -> procSelect = """
                    x.Id AS sampleTailorId, x.ReceiveEmbroiderDate AS receiveEmbroiderDate,
                    x.TailorDate AS tailorDate, x.TailorUser AS tailorUser, x.CompleteNum AS completeNum,
                    x.TailorUnitPrice AS tailorUnitPrice, x.ToCostDate AS toCostDate,
                    x.ToDesignDate AS toDesignDate, x.CompleteDate AS completeDate,
                    x.TailorRemark AS tailorRemark, IFNULL(x.ComleteStatus, 0) AS comleteStatus
                    """;
            default -> procSelect = """
                    x.Id AS sampleSecProcessId, x.ReceiveDraftDesignDate AS receiveDraftDesignDate,
                    x.Merchandiser AS merchandiser, x.ProcessVdId AS processVdId,
                    x.ProcessVdId2 AS processVdId2, x.ProcessPrice AS processPrice,
                    x.ProcessPrice2 AS processPrice2, x.ProcessCategory AS processCategory,
                    x.SendDate AS sendDate, x.SendDate2 AS sendDate2,
                    x.TakeBackdDate AS takeBackdDate, x.TakeBackdDate2 AS takeBackdDate2,
                    x.MerchandiserPrice AS merchandiserPrice, x.MerchandiserPrice2 AS merchandiserPrice2,
                    x.CompleteDate AS completeDate, x.ProcessRemark AS processRemark,
                    IFNULL(x.ComleteStatus, 0) AS comleteStatus
                    """;
        }

        String sampleSql = "SELECT so.Id AS sampleOrderId, "
                + "so.OrderNum AS orderNum, so.Status AS status, so.Category AS category, "
                + "so.DevelopType AS developType, so.DevelopVdId AS vdId, vd.VdShortName AS vdShortName, "
                + "ds.DesignCode AS designCode, ds.DesignYear AS designYear, ds.DesignSeason AS designSeason, "
                + "ds.BrandCode AS brandCode, org.OrganizationName AS organizationName, ds.ItemSpu AS itemSpu, "
                + "st.Name AS styleTypeName3, CONCAT(c.Name, '(', c.Code, ')') AS colorName, "
                + procSelect
                + " FROM DS_SampleOrder so "
                + "LEFT JOIN DS_Design ds ON ds.Id = so.DsId "
                + "LEFT JOIN BASE_StyleType st ON st.Id = ds.StyleType1 "
                + "LEFT JOIN SYS_Organization org ON org.OrganizationCode = ds.BrandCode "
                + "LEFT JOIN BASE_Color c ON c.Id = so.ColorId "
                + "LEFT JOIN VD_Vendor vd ON vd.Id = so.DevelopVdId "
                + "LEFT JOIN " + k.table() + " x ON x.SampleOrderId = so.Id"
                + where + " ORDER BY so.CreateDate DESC LIMIT :limit OFFSET :offset";
        List<Map<String, Object>> records = namedJdbc.queryForList(sampleSql, p);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("kind", k.key());
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /** 新增样衣工序填报 */
    @PostMapping("/sample-tasks/{kind}")
    @Operation(summary = "新增样衣工序填报")
    public Result<Map<String, Object>> createSampleTask(@PathVariable String kind,
                                                        @RequestBody Map<String, Object> body) {
        SampleKind k = sampleKind(kind);
        String vdId = scope.requireVdId();
        String sampleOrderId = str(body.get("sampleOrderId"));
        Map<String, Object> so = requireOwnedSampleOrder(sampleOrderId, vdId);
        String existsTable = k.table();
        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM " + existsTable + " WHERE SampleOrderId = ?", Integer.class, sampleOrderId);
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "您好，数据已有更新，请先刷新页面，再操作！");
        }
        if (SAMPLE_SEC.key().equals(k.key())) {
            body = resolveSecProcessVendors(body);
        }
        String id = java.util.UUID.randomUUID().toString();
        String user = currentUserName();
        switch (k.key()) {
            case "paper" -> jdbc.update("""
                    INSERT INTO DS_SamplePaper (Id, SampleOrderId, ReceiveLayoutDate, PaperUser, PaperCategory,
                        PaperNum, PaparCoefficient, PaperRemark, ComleteStatus, CreateBy, CreateDate)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, NOW())
                    """, id, sampleOrderId, dt(body.get("receiveLayoutDate")), str(body.get("paperUser")),
                    str(body.get("paperCategory")), intVal(body.get("paperNum")), dbl(body.get("paparCoefficient")),
                    str(body.get("paperRemark")), user);
            case "tailor" -> jdbc.update("""
                    INSERT INTO DS_SampleTailor (Id, SampleOrderId, ReceiveEmbroiderDate, TailorDate, TailorUser,
                        CompleteNum, TailorUnitPrice, ToCostDate, ToDesignDate, TailorRemark, ComleteStatus, CreateBy, CreateDate)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, NOW())
                    """, id, sampleOrderId, dt(body.get("receiveEmbroiderDate")), dt(body.get("tailorDate")),
                    str(body.get("tailorUser")), intVal(body.get("completeNum")), dbl(body.get("tailorUnitPrice")),
                    dt(body.get("toCostDate")), dt(body.get("toDesignDate")), str(body.get("tailorRemark")), user);
            case "sec-process" -> jdbc.update("""
                    INSERT INTO DS_SampleSecProcess (Id, SampleOrderId, ReceiveDraftDesignDate, Merchandiser,
                        ProcessVdId, ProcessVdId2, ProcessPrice, ProcessPrice2, ProcessCategory,
                        SendDate, SendDate2, TakeBackdDate, TakeBackdDate2, MerchandiserPrice, MerchandiserPrice2,
                        ProcessRemark, ComleteStatus, CreateBy, CreateDate)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, NOW())
                    """, id, sampleOrderId, dt(body.get("receiveDraftDesignDate")), str(body.get("merchandiser")),
                    str(body.get("processVdId")), str(body.get("processVdId2")), dbl(body.get("processPrice")),
                    dbl(body.get("processPrice2")), str(body.get("processCategory")),
                    dt(body.get("sendDate")), dt(body.get("sendDate2")), dt(body.get("takeBackdDate")),
                    dt(body.get("takeBackdDate2")), dbl(body.get("merchandiserPrice")), dbl(body.get("merchandiserPrice2")),
                    str(body.get("processRemark")), user);
            default -> jdbc.update("""
                    INSERT INTO DS_SampleCut (Id, SampleOrderId, MtrCompleteDate, DosingCompleteDate, DosingUser,
                        CutUser, CutNum, DelayReason, CutRemark, ComleteStatus, CreateBy, CreateDate)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, NOW())
                    """, id, sampleOrderId, dt(body.get("mtrCompleteDate")), dt(body.get("dosingCompleteDate")),
                    str(body.get("dosingUser")), str(body.get("cutUser")), intVal(body.get("cutNum")),
                    str(body.get("delayReason")), str(body.get("cutRemark")), user);
        }
        return Result.ok(Map.of(k.idAlias(), id, "sampleOrderId", sampleOrderId));
    }

    /** 编辑样衣工序填报（已完成不可编辑） */
    @PutMapping("/sample-tasks/{kind}/{id}")
    @Operation(summary = "编辑样衣工序填报")
    public Result<Map<String, Object>> updateSampleTask(@PathVariable String kind, @PathVariable String id,
                                                        @RequestBody Map<String, Object> body) {
        SampleKind k = sampleKind(kind);
        String vdId = scope.requireVdId();
        Map<String, Object> row = requireOwnedSampleProcessRow(k, id, vdId);
        requireNotCompleted(row);
        String user = currentUserName();
        switch (k.key()) {
            case "paper" -> jdbc.update("""
                    UPDATE DS_SamplePaper SET ReceiveLayoutDate = ?, PaperUser = ?, PaperCategory = ?,
                      PaperNum = ?, PaparCoefficient = ?, PaperRemark = ?, ModifyBy = ?, ModifyDate = NOW()
                    WHERE Id = ?
                    """, dt(body.get("receiveLayoutDate")), str(body.get("paperUser")), str(body.get("paperCategory")),
                    intVal(body.get("paperNum")), dbl(body.get("paparCoefficient")), str(body.get("paperRemark")), user, id);
            case "tailor" -> jdbc.update("""
                    UPDATE DS_SampleTailor SET ReceiveEmbroiderDate = ?, TailorDate = ?, TailorUser = ?,
                      CompleteNum = ?, TailorUnitPrice = ?, ToCostDate = ?, ToDesignDate = ?, TailorRemark = ?,
                      ModifyBy = ?, ModifyDate = NOW()
                    WHERE Id = ?
                    """, dt(body.get("receiveEmbroiderDate")), dt(body.get("tailorDate")), str(body.get("tailorUser")),
                    intVal(body.get("completeNum")), dbl(body.get("tailorUnitPrice")), dt(body.get("toCostDate")),
                    dt(body.get("toDesignDate")), str(body.get("tailorRemark")), user, id);
            case "sec-process" -> {
                body = resolveSecProcessVendors(body);
                boolean saveAndFinish = "1".equals(str(body.get("saveFlag")));
                if (saveAndFinish) {
                    jdbc.update("""
                            UPDATE DS_SampleSecProcess SET ReceiveDraftDesignDate = ?, Merchandiser = ?,
                              ProcessVdId = ?, ProcessVdId2 = ?, ProcessPrice = ?, ProcessPrice2 = ?,
                              ProcessCategory = ?, SendDate = ?, SendDate2 = ?, TakeBackdDate = ?, TakeBackdDate2 = ?,
                              MerchandiserPrice = ?, MerchandiserPrice2 = ?, ProcessRemark = ?,
                              ComleteStatus = '1', CompleteDate = NOW(), SetCompleteDate = NOW(), SetCompleteBy = ?,
                              ModifyBy = ?, ModifyDate = NOW()
                            WHERE Id = ?
                            """, dt(body.get("receiveDraftDesignDate")), str(body.get("merchandiser")),
                            str(body.get("processVdId")), str(body.get("processVdId2")), dbl(body.get("processPrice")),
                            dbl(body.get("processPrice2")), str(body.get("processCategory")),
                            dt(body.get("sendDate")), dt(body.get("sendDate2")), dt(body.get("takeBackdDate")),
                            dt(body.get("takeBackdDate2")), dbl(body.get("merchandiserPrice")),
                            dbl(body.get("merchandiserPrice2")), str(body.get("processRemark")), user, user, id);
                } else {
                    jdbc.update("""
                            UPDATE DS_SampleSecProcess SET ReceiveDraftDesignDate = ?, Merchandiser = ?,
                              ProcessVdId = ?, ProcessVdId2 = ?, ProcessPrice = ?, ProcessPrice2 = ?,
                              ProcessCategory = ?, SendDate = ?, SendDate2 = ?, TakeBackdDate = ?, TakeBackdDate2 = ?,
                              MerchandiserPrice = ?, MerchandiserPrice2 = ?, ProcessRemark = ?,
                              ModifyBy = ?, ModifyDate = NOW()
                            WHERE Id = ?
                            """, dt(body.get("receiveDraftDesignDate")), str(body.get("merchandiser")),
                            str(body.get("processVdId")), str(body.get("processVdId2")), dbl(body.get("processPrice")),
                            dbl(body.get("processPrice2")), str(body.get("processCategory")),
                            dt(body.get("sendDate")), dt(body.get("sendDate2")), dt(body.get("takeBackdDate")),
                            dt(body.get("takeBackdDate2")), dbl(body.get("merchandiserPrice")),
                            dbl(body.get("merchandiserPrice2")), str(body.get("processRemark")), user, id);
                }
            }
            default -> jdbc.update("""
                    UPDATE DS_SampleCut SET MtrCompleteDate = ?, DosingCompleteDate = ?, DosingUser = ?,
                      CutUser = ?, CutNum = ?, DelayReason = ?, CutRemark = ?, ModifyBy = ?, ModifyDate = NOW()
                    WHERE Id = ?
                    """, dt(body.get("mtrCompleteDate")), dt(body.get("dosingCompleteDate")), str(body.get("dosingUser")),
                    str(body.get("cutUser")), intVal(body.get("cutNum")), str(body.get("delayReason")),
                    str(body.get("cutRemark")), user, id);
        }
        return Result.ok(Map.of(k.idAlias(), id));
    }

    /** 设置完成状态（重复设置拒绝） */
    @PostMapping("/sample-tasks/{kind}/{id}/complete")
    @Operation(summary = "设置样衣工序完成")
    public Result<Map<String, Object>> completeSampleTask(@PathVariable String kind, @PathVariable String id) {
        SampleKind k = sampleKind(kind);
        String vdId = scope.requireVdId();
        Map<String, Object> row = requireOwnedSampleProcessRow(k, id, vdId);
        if (isCompleted(row)) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "已完成状态，无须重复设置！");
        }
        String user = currentUserName();
        switch (k.key()) {
            case "paper" -> jdbc.update("UPDATE DS_SamplePaper SET ComleteStatus = 1, CompleteDate = NOW(), CreateBy = ? WHERE Id = ?", user, id);
            case "tailor" -> jdbc.update("UPDATE DS_SampleTailor SET ComleteStatus = 1, CompleteDate = NOW(), CreateBy = ? WHERE Id = ?", user, id);
            case "sec-process" -> jdbc.update("UPDATE DS_SampleSecProcess SET ComleteStatus = '1', CompleteDate = NOW(), SetCompleteDate = NOW(), SetCompleteBy = ? WHERE Id = ?", user, id);
            default -> jdbc.update("UPDATE DS_SampleCut SET ComleteStatus = '1', CutCompleteDate = NOW(), CreateBy = ? WHERE Id = ?", user, id);
        }
        Map<String, Object> state = jdbc.queryForMap(
                "SELECT ComleteStatus AS comleteStatus, " + k.completeColumn() + " AS completeDate FROM " + k.table() + " WHERE Id = ?", id);
        return Result.ok(state);
    }

    /** 删除样衣二次加工填报（仅二次加工有删除；已完成不可删） */
    @org.springframework.web.bind.annotation.DeleteMapping("/sample-tasks/sec-process/{id}")
    @Operation(summary = "删除样衣二次加工填报")
    public Result<Void> deleteSampleSecProcess(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> row = requireOwnedSampleProcessRow(SAMPLE_SEC, id, vdId);
        if (isCompleted(row)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成状态状态不能删除！");
        }
        jdbc.update("DELETE FROM DS_SampleSecProcess WHERE Id = ?", id);
        return Result.ok();
    }

    private SampleKind sampleKind(String kind) {
        return switch (kind == null ? "" : kind) {
            case "cut" -> SAMPLE_CUT;
            case "paper" -> SAMPLE_PAPER;
            case "sec-process" -> SAMPLE_SEC;
            case "tailor" -> SAMPLE_TAILOR;
            default -> throw new BizException(ErrorCode.MISSING_PARAMETER, "未知样衣工序: " + kind);
        };
    }

    /** 校验样衣工单属于当前供应商并返回工单信息 */
    private Map<String, Object> requireOwnedSampleOrder(String sampleOrderId, String vdId) {
        if (!StringUtils.hasText(sampleOrderId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleOrderId必填");
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT Id, DevelopVdId, DevelopType FROM DS_SampleOrder WHERE Id = ?", sampleOrderId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到样衣数据");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("DevelopVdId")));
        return rows.get(0);
    }

    /** 按工序记录 Id 校验归属（经样衣工单 DevelopVdId） */
    private Map<String, Object> requireOwnedSampleProcessRow(SampleKind k, String id, String vdId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT x.Id AS id, x.SampleOrderId AS sampleOrderId, x.ComleteStatus AS comleteStatus,
                       so.DevelopVdId AS developVdId
                  FROM %s x
                  JOIN DS_SampleOrder so ON so.Id = x.SampleOrderId
                 WHERE x.Id = ?
                """.formatted(k.table()), id);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("developVdId")));
        return rows.get(0);
    }

    private static void requireNotCompleted(Map<String, Object> row) {
        if (isCompleted(row)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "完成状态，无法编辑！");
        }
    }

    private static boolean isCompleted(Map<String, Object> row) {
        Object v = row == null ? null : row.get("comleteStatus");
        if (v instanceof Number n) {
            return n.intValue() == 1;
        }
        return v != null && "1".equals(String.valueOf(v).trim());
    }

    /** 二次加工：加工厂必填且分类须为加工商；第二加工厂可选（空则置空）。返回可写副本，避免修改调用方 Map。 */
    private java.util.LinkedHashMap<String, Object> resolveSecProcessVendors(Map<String, Object> body) {
        java.util.LinkedHashMap<String, Object> out = new java.util.LinkedHashMap<>(body);
        out.put("processVdId", resolveProcessor(out.get("shortName"), str(out.get("processVdId")), "加工厂1"));
        String shortName2 = str(out.get("shortName2"));
        if (!StringUtils.hasText(shortName2) && !StringUtils.hasText(str(out.get("processVdId2")))) {
            out.put("processVdId2", null);
            return out;
        }
        out.put("processVdId2", resolveProcessor(out.get("shortName2"), str(out.get("processVdId2")), "加工厂2"));
        return out;
    }

    private String resolveProcessor(Object shortNameObj, String processVdId, String label) {
        String shortName = shortNameObj == null ? null : String.valueOf(shortNameObj).trim();
        String vdId = processVdId;
        if (StringUtils.hasText(shortName)) {
            List<Map<String, Object>> rows = jdbc.queryForList(
                    "SELECT Id, VdCategory FROM VD_Vendor WHERE VdShortName = ?", shortName);
            if (rows.isEmpty()) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                        String.format("找不到%s【%s】！", label, shortName));
            }
            if (!"加工商".equals(str(rows.get(0).get("VdCategory")))) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                        String.format("%s【%s】不合法，请选择供应商分类为“加工商”的加工厂！", label, shortName));
            }
            return str(rows.get(0).get("Id"));
        }
        if (!StringUtils.hasText(vdId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, label + "不能为空！");
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT VdShortName, VdCategory FROM VD_Vendor WHERE Id = ?", vdId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    String.format("找不到%s【%s】！", label, vdId));
        }
        if (!"加工商".equals(str(rows.get(0).get("VdCategory")))) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    String.format("%s【%s】不合法，请选择供应商分类为“加工商”的加工厂！", label, str(rows.get(0).get("VdShortName"))));
        }
        return vdId;
    }

    private static java.time.LocalDateTime dt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof java.time.LocalDateTime ldt) {
            return ldt;
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return java.time.LocalDateTime.parse(s.length() == 10 ? s + "T00:00:00" : s.replace(' ', 'T'));
        } catch (RuntimeException e) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "日期格式不正确: " + s);
        }
    }

    private static Integer intVal(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() ? null : Integer.valueOf(s);
    }

    private static Double dbl(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() ? null : Double.valueOf(s);
    }

    // ==================== 余料入库（原 VD/MtrOddMtrIn） ====================

    @GetMapping("/odd-mtr-ins")
    @Operation(summary = "余料入库单列表（当前供应商）")
    public Result<Map<String, Object>> oddMtrIns(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        String where = " WHERE VdId = :vdId\n";
        if (StringUtils.hasText(orderNum)) {
            where += " AND OrderNum LIKE :kw\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*) FROM MTR_OddMtrInHeader" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT HeadId AS headId, OrderNum AS orderNum, VdId AS vdId,
                       AuditStatus AS auditStatus, Remark AS remark,
                       CreateBy AS createBy, CreateDate AS createDate
                FROM MTR_OddMtrInHeader
                """ + where + " ORDER BY CreateDate DESC LIMIT :limit OFFSET :offset", p);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    @PostMapping("/odd-mtr-ins")
    @Operation(summary = "新增余料入库单")
    public Result<Map<String, Object>> createOddMtrIn(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        Integer vendorExists = jdbc.queryForObject("SELECT COUNT(*) FROM VD_Vendor WHERE Id = ?", Integer.class, vdId);
        if (vendorExists == null || vendorExists == 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "您当前登录账号不是供应商账号，请确认后再新增！");
        }
        String headId = java.util.UUID.randomUUID().toString();
        String orderNum = orderNumGenerator.next(com.easywing.platform.scm.production.service.PortalOrderNumGenerator.CAT_ODD_MTR_IN);
        jdbc.update("""
                INSERT INTO MTR_OddMtrInHeader (HeadId, VdId, OrderNum, Remark, AuditStatus, CreateBy, CreateDate)
                VALUES (?, ?, ?, ?, 0, ?, NOW())
                """, headId, vdId, orderNum, str(body == null ? null : body.get("remark")), currentUserName());
        return Result.ok(Map.of("headId", headId, "orderNum", orderNum, "vdId", vdId));
    }

    @PutMapping("/odd-mtr-ins/{headId}")
    @Operation(summary = "编辑余料入库单")
    public Result<Void> updateOddMtrIn(@PathVariable String headId, @RequestBody Map<String, Object> body) {
        Map<String, Object> row = requireOwnedOddHeader(headId);
        requireAuditEditable(row.get("auditStatus"), "编辑");
        jdbc.update("UPDATE MTR_OddMtrInHeader SET Remark = ?, ModifyBy = ?, ModifyDate = NOW() WHERE HeadId = ?",
                str(body == null ? null : body.get("remark")), currentUserName(), headId);
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/odd-mtr-ins/{headId}")
    @Operation(summary = "删除余料入库单")
    public Result<Void> deleteOddMtrIn(@PathVariable String headId) {
        Map<String, Object> row = requireOwnedOddHeader(headId);
        requireAuditEditable(row.get("auditStatus"), "删除");
        jdbc.update("DELETE FROM MTR_OddMtrInLine WHERE HeadId = ?", headId);
        jdbc.update("DELETE FROM MTR_OddMtrInHeader WHERE HeadId = ?", headId);
        return Result.ok();
    }

    @GetMapping("/odd-mtr-ins/{headId}/lines")
    @Operation(summary = "余料入库明细")
    public Result<List<Map<String, Object>>> oddMtrInLines(@PathVariable String headId) {
        requireOwnedOddHeader(headId);
        return Result.ok(namedJdbc.queryForList("""
                SELECT l.LineId AS lineId, l.HeadId AS headId, l.MtrOutOrderNum AS mtrOutOrderNum,
                       l.MtrCodeId AS mtrCodeId, mc.ItemCode AS itemCode, mc.ItemName AS itemName,
                       m.MtrName AS mtrName, m.MtrUnit AS mtrUnit,
                       l.InQty AS inQty, l.WarehouseId AS warehouseId, w.WarehouseName AS warehouseName,
                       l.Remark AS remark, l.CreateDate AS createDate
                  FROM MTR_OddMtrInLine l
                  LEFT JOIN MTR_MaterielCode mc ON mc.Id = l.MtrCodeId
                  LEFT JOIN MTR_Materiel m ON m.Id = mc.MtrId
                  LEFT JOIN MTR_Warehouse w ON w.Id = l.WarehouseId
                 WHERE l.HeadId = :headId
                 ORDER BY l.CreateDate ASC
                """, new MapSqlParameterSource("headId", headId)));
    }

    @PostMapping("/odd-mtr-ins/{headId}/lines")
    @Operation(summary = "新增余料入库明细")
    public Result<Map<String, Object>> createOddMtrInLine(@PathVariable String headId,
                                                          @RequestBody Map<String, Object> body) {
        Map<String, Object> header = requireOwnedOddHeader(headId);
        requireAuditEditable(header.get("auditStatus"), "编辑");
        String mtrCodeId = str(body.get("mtrCodeId"));
        String warehouseId = str(body.get("warehouseId"));
        if (!StringUtils.hasText(mtrCodeId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码必填");
        }
        Integer exists = jdbc.queryForObject("""
                SELECT COUNT(*) FROM MTR_OddMtrInLine WHERE HeadId = ? AND MtrCodeId = ? AND WarehouseId <=> ?
                """, Integer.class, headId, mtrCodeId, warehouseId);
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("出库单号【%s】，物料编码【%s】，库位【%s】已存在，不可以重复添加！",
                            header.get("orderNum"), itemCodeOf(mtrCodeId), warehouseNameOf(warehouseId)));
        }
        String lineId = java.util.UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO MTR_OddMtrInLine (LineId, HeadId, MtrOutOrderNum, MtrCodeId, InQty, WarehouseId, Remark, CreateBy, CreateDate)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())
                """, lineId, headId, str(body.get("mtrOutOrderNum")), mtrCodeId, dbl(body.get("inQty")),
                warehouseId, str(body.get("remark")), currentUserName());
        return Result.ok(Map.of("lineId", lineId, "headId", headId));
    }

    @PutMapping("/odd-mtr-ins/{headId}/lines/{lineId}")
    @Operation(summary = "编辑余料入库明细")
    public Result<Void> updateOddMtrInLine(@PathVariable String headId, @PathVariable String lineId,
                                           @RequestBody Map<String, Object> body) {
        Map<String, Object> header = requireOwnedOddHeader(headId);
        requireAuditEditable(header.get("auditStatus"), "编辑");
        Map<String, Object> line = requireOddLine(headId, lineId);
        String mtrCodeId = str(body.get("mtrCodeId"));
        String warehouseId = str(body.get("warehouseId"));
        Integer exists = jdbc.queryForObject("""
                SELECT COUNT(*) FROM MTR_OddMtrInLine
                 WHERE HeadId = ? AND MtrCodeId <=> ? AND WarehouseId <=> ? AND LineId <> ?
                """, Integer.class, headId, mtrCodeId, warehouseId, lineId);
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("出库单号【%s】，物料编码【%s】，库位【%s】已存在，不可以重复添加！",
                            header.get("orderNum"), itemCodeOf(mtrCodeId), warehouseNameOf(warehouseId)));
        }
        jdbc.update("""
                UPDATE MTR_OddMtrInLine
                   SET MtrOutOrderNum = ?, MtrCodeId = ?, InQty = ?, WarehouseId = ?, Remark = ?,
                       ModifyBy = ?, ModifyDate = NOW()
                 WHERE LineId = ?
                """, str(body.get("mtrOutOrderNum")), mtrCodeId, dbl(body.get("inQty")), warehouseId,
                str(body.get("remark")), currentUserName(), lineId);
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/odd-mtr-ins/{headId}/lines/{lineId}")
    @Operation(summary = "删除余料入库明细")
    public Result<Void> deleteOddMtrInLine(@PathVariable String headId, @PathVariable String lineId) {
        Map<String, Object> header = requireOwnedOddHeader(headId);
        requireAuditEditable(header.get("auditStatus"), "删除");
        requireOddLine(headId, lineId);
        jdbc.update("DELETE FROM MTR_OddMtrInLine WHERE LineId = ?", lineId);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedOddHeader(String headId) {
        String vdId = scope.requireVdId();
        if (!StringUtils.hasText(headId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "HeadId必填");
        }
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT HeadId AS headId, VdId AS vdId, OrderNum AS orderNum, AuditStatus AS auditStatus
                  FROM MTR_OddMtrInHeader WHERE HeadId = ?
                """, headId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("vdId")));
        return rows.get(0);
    }

    private Map<String, Object> requireOddLine(String headId, String lineId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT LineId, HeadId FROM MTR_OddMtrInLine WHERE LineId = ? AND HeadId = ?", lineId, headId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        return rows.get(0);
    }

    private String itemCodeOf(String mtrCodeId) {
        if (!StringUtils.hasText(mtrCodeId)) {
            return "";
        }
        List<String> r = jdbc.queryForList("SELECT ItemCode FROM MTR_MaterielCode WHERE Id = ?", String.class, mtrCodeId);
        return r.isEmpty() || r.get(0) == null ? mtrCodeId : r.get(0);
    }

    private String warehouseNameOf(String warehouseId) {
        if (!StringUtils.hasText(warehouseId)) {
            return "";
        }
        List<String> r = jdbc.queryForList("SELECT WarehouseName FROM MTR_Warehouse WHERE Id = ?", String.class, warehouseId);
        return r.isEmpty() || r.get(0) == null ? warehouseId : r.get(0);
    }

    private static void requireAuditEditable(Object status, String action) {
        Integer v = null;
        if (status instanceof Number n) {
            v = n.intValue();
        } else if (status != null && StringUtils.hasText(String.valueOf(status))) {
            try { v = Integer.valueOf(String.valueOf(status).trim()); } catch (RuntimeException ignored) { v = null; }
        }
        if (!(v == null || v == 0 || v == 2)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前审核状态不能" + action + "！");
        }
    }

    private static boolean isAuditEditable(Object status) {
        if (status instanceof Number n) {
            return n.intValue() == 0 || n.intValue() == 2;
        }
        if (status == null) {
            return true;
        }
        String s = String.valueOf(status).trim();
        return s.isEmpty() || "0".equals(s) || "2".equals(s);
    }

    // ==================== 异常每日反馈（原 PDC/Exception，供应商侧填报） ====================

    @GetMapping("/exceptions")
    @Operation(summary = "异常每日反馈列表（当前供应商）")
    public Result<Map<String, Object>> exceptions(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        String where = """
                  FROM PDC_Exception e
                  JOIN PO_ProductLine pl ON pl.LineId = e.PoProductLineId
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                 WHERE oa.VdId = :vdId
                """;
        if (StringUtils.hasText(orderNum)) {
            where += " AND ph.OrderNum LIKE :kw\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*)" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT e.Id AS id, e.PoProductLineId AS poProductLineId, ph.OrderNum AS orderNum,
                       sk.ItemSkc AS itemSkc, sk.ItemSpu AS itemSpu,
                       e.ExceptionStatus AS exceptionStatus, e.ExceptionDate AS exceptionDate,
                       e.ExceptionType AS exceptionType, e.MtrCodeId AS mtrCodeId,
                       mc.ItemCode AS itemCode, e.ExceptionDesc AS exceptionDesc,
                       e.ExceptionManage1 AS exceptionManage1, e.ExceptionManage2 AS exceptionManage2,
                       e.ExceptionManage3 AS exceptionManage3, e.ExceptionManage4 AS exceptionManage4,
                       e.ExceptionManage5 AS exceptionManage5,
                       e.CompleteUser AS completeUser, e.CompleteDate AS completeDate,
                       e.Remark AS remark, e.CreateDate AS createDate
                """ + where + " ORDER BY e.CreateDate DESC LIMIT :limit OFFSET :offset", p);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    @PostMapping("/exceptions")
    @Operation(summary = "新增异常反馈")
    public Result<Map<String, Object>> createException(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String lineId = str(body.get("poProductLineId"));
        Map<String, Object> line = requireOwnedProductLine(lineId, vdId);
        String type = str(body.get("exceptionType"));
        if (type != null) {
            type = type.trim();
        }
        validateExceptionDuplicate(line, type, str(body.get("mtrCodeId")), null);
        String id = java.util.UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO PDC_Exception
                  (Id, PoProductLineId, ExceptionStatus, ExceptionDate, ExceptionType, MtrCodeId, VdMtrId,
                   ExceptionDesc, Remark, CreateBy, CreateDate)
                VALUES (?, ?, '待处理', ?, ?, ?, ?, ?, ?, ?, NOW())
                """, id, lineId, dt(body.get("exceptionDate")), type, str(body.get("mtrCodeId")),
                str(body.get("vdMtrId")), str(body.get("exceptionDesc")), str(body.get("remark")), currentUserName());
        return Result.ok(Map.of("id", id, "poProductLineId", lineId));
    }

    @PutMapping("/exceptions/{id}")
    @Operation(summary = "编辑异常反馈")
    public Result<Void> updateException(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedException(id, vdId);
        String lineId = str(body.get("poProductLineId"));
        if (!StringUtils.hasText(lineId)) {
            lineId = str(old.get("poProductLineId"));
        }
        Map<String, Object> line = requireOwnedProductLine(lineId, vdId);
        String type = str(body.get("exceptionType"));
        if (type != null) {
            type = type.trim();
        }
        validateExceptionDuplicate(line, type, str(body.get("mtrCodeId")), id);
        jdbc.update("""
                UPDATE PDC_Exception
                   SET PoProductLineId = ?, ExceptionDate = ?, ExceptionType = ?, MtrCodeId = ?, VdMtrId = ?,
                       ExceptionDesc = ?, Remark = ?, ModifyBy = ?, ModifyDate = NOW()
                 WHERE Id = ?
                """, lineId, dt(body.get("exceptionDate")), type, str(body.get("mtrCodeId")),
                str(body.get("vdMtrId")), str(body.get("exceptionDesc")), str(body.get("remark")),
                currentUserName(), id);
        return Result.ok();
    }

    @PostMapping("/exceptions/{id}/complete")
    @Operation(summary = "完成异常反馈")
    public Result<Map<String, Object>> completeException(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedException(id, vdId);
        if ("完成".equals(str(old.get("exceptionStatus")))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "已完成状态，无须重复设置！");
        }
        String user = str(old.get("completeUser"));
        if (!StringUtils.hasText(user)) {
            user = currentUserName();
        }
        jdbc.update("""
                UPDATE PDC_Exception
                   SET ExceptionStatus = '完成', CompleteUser = ?, CompleteDate = NOW(),
                       ModifyBy = ?, ModifyDate = NOW()
                 WHERE Id = ?
                """, user, currentUserName(), id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", id);
        out.put("exceptionStatus", "完成");
        out.put("completeUser", user);
        return Result.ok(out);
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/exceptions/{id}")
    @Operation(summary = "删除异常反馈")
    public Result<Void> deleteException(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedException(id, vdId);
        if ("完成".equals(str(old.get("exceptionStatus")))) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成状态不能删除！");
        }
        jdbc.update("DELETE FROM PDC_Exception WHERE Id = ?", id);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedProductLine(String lineId, String vdId) {
        if (!StringUtils.hasText(lineId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "制单行不能为空");
        }
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT pl.LineId AS lineId, pl.ItemSkcId AS itemSkcId,
                       ph.OrderNum AS orderNum, ph.HeadId AS headId, ph.CreateDate AS createDate
                  FROM PO_ProductLine pl
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                 WHERE pl.LineId = ?
                """, lineId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该制单数据");
        }
        assertOrderOwnedByVd(str(rows.get(0).get("orderNum")), vdId);
        return rows.get(0);
    }

    private Map<String, Object> requireOwnedException(String id, String vdId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT e.Id AS id, e.PoProductLineId AS poProductLineId,
                       e.ExceptionStatus AS exceptionStatus, e.ExceptionType AS exceptionType,
                       e.MtrCodeId AS mtrCodeId, e.CompleteUser AS completeUser,
                       e.CompleteDate AS completeDate
                  FROM PDC_Exception e
                  JOIN PO_ProductLine pl ON pl.LineId = e.PoProductLineId
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                 WHERE e.Id = ?
                """, id);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }
        assertOrderOwnedByVd(str(jdbc.queryForObject("""
                SELECT ph.OrderNum FROM PDC_Exception e
                JOIN PO_ProductLine pl ON pl.LineId = e.PoProductLineId
                JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                WHERE e.Id = ?
                """, String.class, id)), vdId);
        return rows.get(0);
    }

    private void validateExceptionDuplicate(Map<String, Object> line, String type, String mtrCodeId, String selfId) {
        String lineId = str(line.get("lineId"));
        String orderNum = str(line.get("orderNum"));
        String itemSkc = "";
        String itemSkcId = str(line.get("itemSkcId"));
        if (StringUtils.hasText(itemSkcId)) {
            List<String> r = jdbc.queryForList("SELECT ItemSkc FROM DS_ItemSkc WHERE Id = ?", String.class, itemSkcId);
            if (!r.isEmpty() && r.get(0) != null) {
                itemSkc = r.get(0);
            }
        }
        String itemCode = StringUtils.hasText(mtrCodeId) ? itemCodeOf(mtrCodeId) : "";
        Integer exists;
        if (!StringUtils.hasText(type)) {
            exists = jdbc.queryForObject("""
                    SELECT COUNT(*) FROM PDC_Exception
                     WHERE PoProductLineId = ? AND (ExceptionType IS NULL OR ExceptionType = '')
                       AND (? IS NULL OR Id <> ?)
                    """, Integer.class, lineId, selfId, selfId);
            if (exists != null && exists > 0) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("制单号【%s】，SKC【%s】不可重复添加！", orderNum, itemSkc));
            }
            return;
        }
        if ("面料".equals(type) || "辅料".equals(type)) {
            exists = jdbc.queryForObject("""
                    SELECT COUNT(*) FROM PDC_Exception
                     WHERE PoProductLineId = ? AND ExceptionType = ? AND MtrCodeId <=> ?
                       AND (? IS NULL OR Id <> ?)
                    """, Integer.class, lineId, type, mtrCodeId, selfId, selfId);
            if (exists != null && exists > 0) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("制单号【%s】，SKC【%s】，异常类型【%s】，物料编码【%s】已存在，不可重复添加！",
                                orderNum, itemSkc, type, itemCode));
            }
            return;
        }
        exists = jdbc.queryForObject("""
                SELECT COUNT(*) FROM PDC_Exception
                 WHERE PoProductLineId = ? AND ExceptionType = ?
                   AND (? IS NULL OR Id <> ?)
                """, Integer.class, lineId, type, selfId, selfId);
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("制单号【%s】，SKC【%s】，异常类型【%s】已存在，不可重复添加！", orderNum, itemSkc, type));
        }
    }

    // ==================== 确认合约货期（原 PDC/ApplyStorageDate，VD 页共用） ====================

    @GetMapping("/apply-storage-dates")
    @Operation(summary = "确认合约货期列表（当前供应商）")
    public Result<Map<String, Object>> applyStorageDates(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        String where = """
                  FROM PDC_ApplyStorageDate a
                  JOIN PO_ProductLine pl ON pl.LineId = a.PoProductLineId
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                 WHERE oa.VdId = :vdId
                """;
        if (StringUtils.hasText(orderNum)) {
            where += " AND ph.OrderNum LIKE :kw\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*)" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT a.Id AS id, a.PoProductLineId AS poProductLineId, ph.OrderNum AS orderNum,
                       a.ApplyStorageDate AS applyStorageDate, a.AuditStatus AS auditStatus,
                       a.Remark AS remark, a.CreateDate AS createDate
                """ + where + " ORDER BY a.CreateDate DESC LIMIT :limit OFFSET :offset", p);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    @PostMapping("/apply-storage-dates")
    @Operation(summary = "新增确认合约货期")
    public Result<Map<String, Object>> createApplyStorageDate(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String lineId = str(body.get("poProductLineId"));
        Map<String, Object> line = requireOwnedProductLine(lineId, vdId);
        java.time.LocalDateTime applyDate = validateApplyStorageDate(line, dt(body.get("applyStorageDate")), null);
        String id = java.util.UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO PDC_ApplyStorageDate (Id, PoProductLineId, ApplyStorageDate, Remark, AuditStatus, CreateBy, CreateDate)
                VALUES (?, ?, ?, ?, 0, ?, NOW())
                """, id, lineId, applyDate, str(body.get("remark")), currentUserName());
        return Result.ok(Map.of("id", id, "poProductLineId", lineId));
    }

    @PutMapping("/apply-storage-dates/{id}")
    @Operation(summary = "编辑确认合约货期")
    public Result<Void> updateApplyStorageDate(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedApplyStorageDate(id, vdId);
        requireAuditEditable(old.get("auditStatus"), "编辑");
        String lineId = str(body.get("poProductLineId"));
        if (!StringUtils.hasText(lineId)) {
            lineId = str(old.get("poProductLineId"));
        }
        Map<String, Object> line = requireOwnedProductLine(lineId, vdId);
        java.time.LocalDateTime applyDate = validateApplyStorageDate(line, dt(body.get("applyStorageDate")), id);
        jdbc.update("""
                UPDATE PDC_ApplyStorageDate
                   SET PoProductLineId = ?, ApplyStorageDate = ?, Remark = ?, ModifyBy = ?, ModifyDate = NOW()
                 WHERE Id = ?
                """, lineId, applyDate, str(body.get("remark")), currentUserName(), id);
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/apply-storage-dates/{id}")
    @Operation(summary = "删除确认合约货期")
    public Result<Void> deleteApplyStorageDate(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedApplyStorageDate(id, vdId);
        requireAuditEditable(old.get("auditStatus"), "删除");
        jdbc.update("DELETE FROM PDC_ApplyStorageDate WHERE Id = ?", id);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedApplyStorageDate(String id, String vdId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT a.Id AS id, a.PoProductLineId AS poProductLineId, a.AuditStatus AS auditStatus
                  FROM PDC_ApplyStorageDate a
                  JOIN PO_ProductLine pl ON pl.LineId = a.PoProductLineId
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                 WHERE a.Id = ? AND oa.VdId = ?
                """, id, vdId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        return rows.get(0);
    }

    private java.time.LocalDateTime validateApplyStorageDate(Map<String, Object> line,
                                                             java.time.LocalDateTime applyDate, String selfId) {
        if (applyDate == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "确认合约货期不能为空！");
        }
        java.time.LocalDateTime orderDate = toLocalDateTime(line == null ? null : line.get("createDate"));
        if (orderDate != null && applyDate.toLocalDate().isBefore(orderDate.toLocalDate())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "确认合约货期不能小于订单创建日期，请检查是否填写错误！");
        }
        if (orderDate != null && applyDate.toLocalDate().isAfter(orderDate.toLocalDate().plusDays(250))) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "确认合约货期过长，请检查是否填写错误！");
        }
        String lineId = str(line.get("lineId"));
        Integer stored = jdbc.queryForObject(
                "SELECT COUNT(*) FROM PDC_StorageOrderLine WHERE PoProductLineId = ?", Integer.class, lineId);
        if (stored != null && stored > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "已有入库，无法操作！");
        }
        Integer dup = jdbc.queryForObject("""
                SELECT COUNT(*) FROM PDC_ApplyStorageDate
                 WHERE PoProductLineId = ? AND (? IS NULL OR Id <> ?)
                """, Integer.class, lineId, selfId, selfId);
        if (dup != null && dup > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "已存在重复数据！");
        }
        return applyDate;
    }

    // ==================== 申请关单（原 PDC/ApplyPoCloseDate，VD 页共用） ====================

    @GetMapping("/apply-close-dates")
    @Operation(summary = "申请关单列表（当前供应商）")
    public Result<Map<String, Object>> applyCloseDates(
            @RequestParam(required = false) String orderNum,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        String where = """
                  FROM PDC_ApplyPoCloseDate a
                  JOIN PO_ProductHeader ph ON ph.HeadId = a.PoProductHeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                 WHERE oa.VdId = :vdId
                """;
        if (StringUtils.hasText(orderNum)) {
            where += " AND ph.OrderNum LIKE :kw\n";
            p.addValue("kw", "%" + orderNum + "%");
        }
        Long total = namedJdbc.queryForObject("SELECT COUNT(*)" + where, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT a.Id AS id, a.PoProductHeadId AS poProductHeadId, ph.OrderNum AS orderNum,
                       a.ApplyCloseDate AS applyCloseDate, a.AuditStatus AS auditStatus,
                       a.Remark AS remark, a.CreateDate AS createDate
                """ + where + " ORDER BY a.CreateDate DESC LIMIT :limit OFFSET :offset", p);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    @PostMapping("/apply-close-dates")
    @Operation(summary = "新增申请关单")
    public Result<Map<String, Object>> createApplyCloseDate(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        Map<String, Object> head = validateApplyCloseDate(body, null, vdId);
        String id = java.util.UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO PDC_ApplyPoCloseDate (Id, PoProductHeadId, ApplyCloseDate, Remark, AuditStatus, CreateBy, CreateDate)
                VALUES (?, ?, ?, ?, 0, ?, NOW())
                """, id, str(head.get("headId")), dt(body.get("applyCloseDate")),
                str(body.get("remark")), currentUserName());
        return Result.ok(Map.of("id", id, "orderNum", str(head.get("orderNum"))));
    }

    @PutMapping("/apply-close-dates/{id}")
    @Operation(summary = "编辑申请关单")
    public Result<Void> updateApplyCloseDate(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedApplyCloseDate(id, vdId);
        if (!isAuditEditable(old.get("auditStatus"))) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前审核状态不能编辑！");
        }
        Map<String, Object> head = validateApplyCloseDate(body, id, vdId);
        jdbc.update("""
                UPDATE PDC_ApplyPoCloseDate
                   SET PoProductHeadId = ?, ApplyCloseDate = ?, Remark = ?, ModifyBy = ?, ModifyDate = NOW()
                 WHERE Id = ?
                """, str(head.get("headId")), dt(body.get("applyCloseDate")), str(body.get("remark")),
                currentUserName(), id);
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/apply-close-dates/{id}")
    @Operation(summary = "删除申请关单")
    public Result<Void> deleteApplyCloseDate(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedApplyCloseDate(id, vdId);
        requireAuditEditable(old.get("auditStatus"), "删除");
        jdbc.update("DELETE FROM PDC_ApplyPoCloseDate WHERE Id = ?", id);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedApplyCloseDate(String id, String vdId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT a.Id AS id, a.PoProductHeadId AS poProductHeadId, a.AuditStatus AS auditStatus
                  FROM PDC_ApplyPoCloseDate a
                  JOIN PO_ProductHeader ph ON ph.HeadId = a.PoProductHeadId
                  JOIN PDC_OrderAllot oa ON oa.OrderNum = ph.OrderNum
                 WHERE a.Id = ? AND oa.VdId = ?
                """, id, vdId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        return rows.get(0);
    }

    private Map<String, Object> validateApplyCloseDate(Map<String, Object> body, String selfId, String vdId) {
        String orderNum = str(body.get("orderNum"));
        if (StringUtils.hasText(orderNum)) {
            orderNum = orderNum.trim();
        }
        if (!StringUtils.hasText(orderNum)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "找不到当前制单号数据");
        }
        List<Map<String, Object>> heads = jdbc.queryForList("""
                SELECT HeadId AS headId, OrderNum AS orderNum, AcctStatus AS acctStatus
                  FROM PO_ProductHeader WHERE OrderNum = ?
                """, orderNum);
        if (heads.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到当前制单号数据");
        }
        java.time.LocalDateTime applyDate = dt(body.get("applyCloseDate"));
        if (applyDate == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "申请关单日期不能为空");
        }
        Integer settledLine = jdbc.queryForObject(
                "SELECT COUNT(*) FROM FNC_AccountLine WHERE OrderNum = ?", Integer.class, orderNum);
        if (settledLine != null && settledLine > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "当前制单已生成结算单，无法操作");
        }
        Object acct = heads.get(0).get("acctStatus");
        boolean settled = acct instanceof Boolean b ? b : (acct instanceof Number n && n.intValue() != 0);
        if (settled) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "当前制单已结算，无法操作");
        }
        assertOrderOwnedByVd(orderNum, vdId);

        java.time.LocalDateTime maxReq = jdbc.queryForObject("""
                SELECT MAX(IFNULL(pl.NewReqStorageDate, pl.StorageOntimeDate))
                  FROM PO_ProductLine pl
                  JOIN PO_ProductHeader ph ON ph.HeadId = pl.HeadId
                 WHERE ph.OrderNum = ?
                """, java.time.LocalDateTime.class, orderNum);
        if (maxReq != null && !applyDate.toLocalDate().isAfter(maxReq.toLocalDate())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    String.format("申请关单日期 必须大于 要求合约货期【%s】", maxReq.toLocalDate()));
        }

        String headId = str(heads.get(0).get("headId"));
        Integer active = jdbc.queryForObject("""
                SELECT COUNT(*) FROM PDC_ApplyPoCloseDate
                 WHERE PoProductHeadId = ? AND (AuditStatus IS NULL OR AuditStatus <> 3)
                   AND (? IS NULL OR Id <> ?)
                """, Integer.class, headId, selfId, selfId);
        if (active != null && active > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "当前制单号已有正在提交的数据，不能重复新增");
        }
        Map<String, Object> head = new LinkedHashMap<>();
        head.put("headId", headId);
        head.put("orderNum", orderNum);
        return head;
    }

    // ==================== 供应商发票抬头（原 VD/VdInvoiceInfo） ====================

    @GetMapping("/invoice-infos")
    @Operation(summary = "供应商发票抬头（当前供应商）")
    public Result<List<Map<String, Object>>> invoiceInfos() {
        String vdId = scope.requireVdId();
        return Result.ok(namedJdbc.queryForList("""
                SELECT vd.Id AS vdId, vd.VdShortName AS vdShortName,
                       ii.Id AS id, ii.InvoiceTitle AS invoiceTitle,
                       ii.IsEnabled AS isEnabled, ii.Remark AS remark
                  FROM VD_Vendor vd
                  LEFT JOIN VD_InvoiceInfo ii ON ii.VdId = vd.Id
                 WHERE vd.Id = :vdId
                """, new MapSqlParameterSource("vdId", vdId)));
    }

    @PostMapping("/invoice-infos")
    @Operation(summary = "新增或保存供应商发票抬头")
    public Result<Map<String, Object>> saveInvoiceInfo(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String id = str(body.get("id"));
        if (StringUtils.hasText(id)) {
            return Result.ok(updateInvoiceInfo(id, body, vdId));
        }
        List<String> existing = jdbc.queryForList(
                "SELECT Id FROM VD_InvoiceInfo WHERE VdId = ?", String.class, vdId);
        if (!existing.isEmpty()) {
            return Result.ok(updateInvoiceInfo(existing.get(0), body, vdId));
        }
        String newId = java.util.UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO VD_InvoiceInfo (Id, VdId, InvoiceTitle, IsEnabled, Remark, CreateBy, CreateDate)
                VALUES (?, ?, ?, ?, ?, ?, NOW())
                """, newId, vdId, str(body.get("invoiceTitle")), boolVal(body.get("isEnabled"), true),
                str(body.get("remark")), currentUserName());
        return Result.ok(Map.of("id", newId, "vdId", vdId));
    }

    @PutMapping("/invoice-infos/{id}")
    @Operation(summary = "编辑供应商发票抬头")
    public Result<Map<String, Object>> updateInvoiceInfo(@PathVariable String id,
                                                         @RequestBody Map<String, Object> body) {
        return Result.ok(updateInvoiceInfo(id, body, scope.requireVdId()));
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/invoice-infos/{id}")
    @Operation(summary = "删除供应商发票抬头")
    public Result<Void> deleteInvoiceInfo(@PathVariable String id) {
        String vdId = scope.requireVdId();
        List<String> owners = jdbc.queryForList(
                "SELECT VdId FROM VD_InvoiceInfo WHERE Id = ?", String.class, id);
        if (owners.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未添加抬头数据，不能删除");
        }
        scope.assertOwnedByCurrentVd(owners.get(0));
        jdbc.update("DELETE FROM VD_InvoiceInfo WHERE Id = ?", id);
        return Result.ok();
    }

    private Map<String, Object> updateInvoiceInfo(String id, Map<String, Object> body, String vdId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT VdId FROM VD_InvoiceInfo WHERE Id = ?", id);
        if (rows.isEmpty()) {
            String newId = java.util.UUID.randomUUID().toString();
            jdbc.update("""
                    INSERT INTO VD_InvoiceInfo (Id, VdId, InvoiceTitle, IsEnabled, Remark, CreateBy, CreateDate, ModifyBy, ModifyDate)
                    VALUES (?, ?, ?, ?, ?, ?, NOW(), ?, NOW())
                    """, newId, vdId, str(body.get("invoiceTitle")), boolVal(body.get("isEnabled"), true),
                    str(body.get("remark")), currentUserName(), currentUserName());
            return Map.of("id", newId, "vdId", vdId);
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("VdId")));
        jdbc.update("""
                UPDATE VD_InvoiceInfo
                   SET InvoiceTitle = ?, IsEnabled = ?, Remark = ?, ModifyBy = ?, ModifyDate = NOW()
                 WHERE Id = ?
                """, str(body.get("invoiceTitle")), boolVal(body.get("isEnabled"), true),
                str(body.get("remark")), currentUserName(), id);
        return Map.of("id", id, "vdId", vdId);
    }

    private static Boolean boolVal(Object v, boolean defaultValue) {
        if (v == null) {
            return defaultValue;
        }
        if (v instanceof Boolean b) {
            return b;
        }
        if (v instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(s) || "1".equals(s);
    }

    // ==================== 物料供应商评审（原 VD/MtrVdRev） ====================

    @GetMapping("/material-reviews")
    @Operation(summary = "物料供应商评审列表（当前供应商）")
    public Result<Map<String, Object>> materialReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        MapSqlParameterSource p = new MapSqlParameterSource("vdId", vdId);
        Long total = namedJdbc.queryForObject("""
                SELECT COUNT(*) FROM VD_MtrVdReview WHERE VdId = :vdId
                """, p, Long.class);
        p.addValue("limit", safeSize);
        p.addValue("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = namedJdbc.queryForList("""
                SELECT r.Id AS id, r.VdId AS vdId, r.CurRevCycle AS curRevCycle,
                       r.CurRevStatus AS curRevStatus,
                       r.CurValidityStart AS curValidityStart, r.CurValidityEnd AS curValidityEnd,
                       CASE WHEN r.CurValidityEnd IS NULL THEN NULL
                            WHEN DATEDIFF(r.CurValidityEnd, CURDATE()) < 0 THEN 0
                            ELSE DATEDIFF(r.CurValidityEnd, DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                       END AS validityDays,
                       r.NewRevCycle AS newRevCycle,
                       r.NewValidityStart AS newValidityStart, r.NewValidityEnd AS newValidityEnd,
                       r.AuditStatus AS auditStatus, r.Remark AS remark,
                       vd.VdCodeOld AS vdCode, vd.VdShortName AS vdShortName, vd.VdName AS vdName,
                       vd.VdCategory AS vdCategory, vd.MtrVdLevel AS mtrVdLevel,
                       vs.MtrPoAmtTotal AS mtrPoAmtTotal, vs.MtrPoAmtTotal1M AS mtrPoAmtTotal1M,
                       vs.MtrPoFirstDate AS mtrPoFirstDate, vs.MtrPoLastDate AS mtrPoLastDate
                  FROM VD_MtrVdReview r
                  JOIN VD_Vendor vd ON vd.Id = r.VdId
                  LEFT JOIN VD_VendorSum vs ON vs.VdId = r.VdId
                 WHERE r.VdId = :vdId
                 ORDER BY r.CreateDate DESC
                 LIMIT :limit OFFSET :offset
                """, p);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    @PutMapping("/material-reviews/{id}")
    @Operation(summary = "编辑物料供应商评审（新审核周期/有效期）")
    public Result<Void> updateMaterialReview(@PathVariable String id, @RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String newCycle = str(body.get("newRevCycle"));
        if (!StringUtils.hasText(newCycle)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "请选择【新•审核周期】");
        }
        java.time.LocalDateTime start = dt(body.get("newValidityStart"));
        java.time.LocalDateTime end = dt(body.get("newValidityEnd"));
        if (start != null && start.isBefore(java.time.LocalDateTime.now().minusDays(1))) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "【新•有效期(起)】时间不能是过去时间");
        }
        if (start != null && end != null && start.isAfter(end)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "【新•有效期(起)】时间 不能比 【新•有效期(止)】时间晚");
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT Id, VdId, AuditStatus FROM VD_MtrVdReview WHERE Id = ?", id);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "没有找到对应的评审记录");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("VdId")));
        Object audit = rows.get(0).get("AuditStatus");
        boolean reaudit = audit instanceof Number n && n.intValue() == 3;
        if (reaudit) {
            // 原系统：已通过后编辑会自动反审；此处退回待提交状态等待重审
            jdbc.update("""
                    UPDATE VD_MtrVdReview
                       SET NewRevCycle = ?, NewValidityStart = ?, NewValidityEnd = ?, Remark = ?,
                           AuditStatus = 0, ModifyBy = ?, ModifyDate = NOW()
                     WHERE Id = ?
                    """, newCycle, start, end, str(body.get("remark")), currentUserName(), id);
        } else {
            jdbc.update("""
                    UPDATE VD_MtrVdReview
                       SET NewRevCycle = ?, NewValidityStart = ?, NewValidityEnd = ?, Remark = ?,
                           ModifyBy = ?, ModifyDate = NOW()
                     WHERE Id = ?
                    """, newCycle, start, end, str(body.get("remark")), currentUserName(), id);
        }
        return Result.ok();
    }

    private static java.time.LocalDateTime toLocalDateTime(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof java.time.LocalDateTime ldt) {
            return ldt;
        }
        if (v instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (v instanceof java.time.LocalDate ld) {
            return ld.atStartOfDay();
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return java.time.LocalDateTime.parse(s.length() == 10 ? s + "T00:00:00" : s.replace(' ', 'T'));
        } catch (RuntimeException e) {
            return null;
        }
    }
}
