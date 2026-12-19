package com.easywing.platform.scm.production.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.mapper.VdPortalMapper;
import com.easywing.platform.scm.production.service.OrderAllotService;
import com.easywing.platform.scm.production.service.VdScopeResolver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    private final VdPortalMapper portalMapper;
    private final com.easywing.platform.scm.production.service.PortalOrderNumGenerator orderNumGenerator;

    public VdPortalController(
            VdScopeResolver scope,
            OrderAllotService orderAllotService,
            VdPortalMapper portalMapper,
            com.easywing.platform.scm.production.service.PortalOrderNumGenerator orderNumGenerator) {
        this.scope = scope;
        this.orderAllotService = orderAllotService;
        this.portalMapper = portalMapper;
        this.orderNumGenerator = orderNumGenerator;
    }

    /**
     * 门户首页概览：当前供应商的订单数、待确认数、生产中等关键指标。
     */
    @GetMapping("/overview")
    @Operation(summary = "门户概览（当前供应商）")
    public Result<Map<String, Object>> overview() {
        String vdId = scope.requireVdId();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("vdId", vdId);
        out.put("orderCount", portalMapper.countOrdersByVd(vdId));
        out.put("unconfirmedCount", portalMapper.countUnconfirmedByVd(vdId));
        out.put("producingCount", portalMapper.countProducingByVd(vdId));
        out.put("pendingStorageCount", portalMapper.countPendingStorageByVd(vdId));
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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countOrders(vdId, orderNumFilter, orderStatus);
        List<Map<String, Object>> records =
                portalMapper.selectOrders(vdId, orderNumFilter, orderStatus, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        return Result.ok(portalMapper.selectOrderLines(orderNum));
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

    /** 校验订单属于当前供应商 */
    private void assertOrderOwnedByVd(String orderNum, String vdId) {
        if (portalMapper.countOrderAllotByOrderNumAndVd(orderNum, vdId) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该订单分配给您的数据: " + orderNum);
        }
    }

    /** 校验分配单属于当前供应商（防按 allotId 越权） */
    private void assertAllotOwnedByVd(String allotId, String vdId) {
        String owner = portalMapper.selectAllotOwnerVd(allotId);
        scope.assertOwnedByCurrentVd(owner);
    }

    private String currentUserName() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        return auth == null || auth.getName() == null ? "供应商" : auth.getName();
    }

    private Map<String, Object> orderConfirmState(String allotId) {
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> row = portalMapper.selectOrderConfirmState(allotId);
        out.put("allotId", allotId);
        out.put(
                "isVdConfirm",
                Boolean.TRUE.equals(toBool(row.get("isVdConfirm")))
                        || "1".equals(String.valueOf(row.get("isVdConfirm"))));
        out.put(
                "isVdConfirmText",
                (Boolean.TRUE.equals(toBool(row.get("isVdConfirm")))
                                || "1".equals(String.valueOf(row.get("isVdConfirm"))))
                        ? "是"
                        : "否");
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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countReserveStorages(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectReserveStorages(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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

        if (portalMapper.countPoHeaderDone(relOrderNum) > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "订单已完成，不能预约入库！");
        }

        String warehouseId = str(body.get("warehouseId"));
        if (!StringUtils.hasText(warehouseId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "预约仓库必填");
        }
        List<Map<String, Object>> wh = portalMapper.selectWarehouseById(warehouseId);
        if (wh.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到预约仓库！");
        }
        Object enabled = wh.get(0).get("IsEnabled");
        boolean isEnabled = enabled instanceof Boolean b ? b : (enabled instanceof Number n && n.intValue() != 0);
        if (!isEnabled) {
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION, "预约仓库【" + wh.get(0).get("WarehouseName") + "】已禁用，无法预约！");
        }

        String headId = java.util.UUID.randomUUID().toString();
        String orderNum = orderNumGenerator.next(
                com.easywing.platform.scm.production.service.PortalOrderNumGenerator.CAT_RESERVE_STORAGE);
        portalMapper.insertReserveStorageHeader(headId, orderNum, relOrderNum, str(body.get("remark")));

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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countDelayApplies(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectDelayApplies(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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

        if (portalMapper.countPoHeaderDone(relOrderNum) > 0) {
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION, String.format("您好，制单号为【%s】已是完成状态，不能再做延期申请操作！", relOrderNum));
        }

        String headId = java.util.UUID.randomUUID().toString();
        // 延期申请复用 production 服务的单号类别（Y 前缀），与内部页面一致
        String orderNum = orderNumGenerator.next("Y");
        portalMapper.insertDelayApplyHeader(
                headId,
                orderNum,
                relOrderNum,
                str(body.get("dutyDept")),
                str(body.get("dutyUser")),
                str(body.get("remark")));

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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countMarkupApplies(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectMarkupApplies(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        List<Map<String, Object>> line = portalMapper.selectProductLineWithOrder(lineId);
        if (line.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "制单号不存在");
        }
        String poOrderNum = str(line.get(0).get("orderNum"));
        assertOrderOwnedByVd(poOrderNum, vdId);

        // 已有第一次入库记录 → 不可再改价
        if (portalMapper.countStorageOrderLineByLineId(lineId) > 0) {
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION, String.format("制单号为【%s】已有第一次入库记录，不能再操作价格变更申请", poOrderNum));
        }
        // 同一制单行不可重复申请
        if (portalMapper.countMarkupApplyHeaderByLineId(lineId) > 0) {
            throw new BizException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS, String.format("制单号【%s】已存在价格变更申请，不可重复添加！", poOrderNum));
        }

        String headId = java.util.UUID.randomUUID().toString();
        portalMapper.insertMarkupApplyHeader(headId, lineId, str(body.get("remark")));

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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countTakeMtrsByVd(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectTakeMtrsByVd(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        if (StringUtils.hasText(itemSpu) && portalMapper.countSkcOrDesignByItemSpu(itemSpu) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "您输入的款号不存在,请确认后再填写！");
        }
        String headId = java.util.UUID.randomUUID().toString();
        String orderNum = orderNumGenerator.next(
                com.easywing.platform.scm.production.service.PortalOrderNumGenerator.CAT_TAKE_MTR);
        portalMapper.insertTakeMtrHeader(
                headId,
                vdId,
                orderNum,
                str(body.get("orderCatagory")),
                str(body.get("relOrderNum")),
                itemSpu,
                str(body.get("takeUser")),
                str(body.get("takeCatagory")),
                str(body.get("remark")));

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
    private static final java.util.Map<String, String> PORTAL_REPORTS = new java.util.LinkedHashMap<>() {
        {
            put("VD_PDC_SCH", "生产进度报表");
            put("VD_STORAGE_ORDER", "成品入库明细");
            put("VD_PDC_RTQ", "入库预约+收货+检验");
            put("VD_STORAGE_RETURN", "入库前退货");
            put("VD_FOB_ORDER", "FOB采购单");
        }
    };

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
        // 读取报表定义（DefCode 白名单已校验）
        List<Map<String, Object>> defs = portalMapper.selectRptDefinitionByCode(defCode);
        if (defs.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表未注册或已停用: " + defCode);
        }
        String sqlText = String.valueOf(defs.get(0).get("SqlText"));
        String base = stripTrailingSemicolon(sqlText);

        Map<String, Object> bindParams = buildPortalReportParams(vdId, params);
        bindParams.put("sql", toMyBatisSql(base));

        int safeSize = size <= 0 ? 50 : Math.min(size, 500);
        int safePage = Math.max(page, 1);
        long total = PortalReportRunner.count(bindParams);
        bindParams.put("limit", safeSize);
        bindParams.put("offset", (safePage - 1) * safeSize);
        List<Map<String, Object>> records = PortalReportRunner.page(bindParams);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("defCode", defCode);
        out.put("defName", PORTAL_REPORTS.get(defCode));
        out.put("records", records);
        out.put("total", total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /** 组装门户报表参数：vdId 强制由后端注入，忽略前端传值 */
    private Map<String, Object> buildPortalReportParams(String vdId, Map<String, Object> params) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("p_vdId", vdId);
        for (String key : List.of("orderNum", "dateFrom", "dateTo")) {
            Object v = params == null ? null : params.get(key);
            if (v instanceof String sv && sv.isBlank()) {
                v = null;
            }
            p.put("p_" + key, v);
        }
        return p;
    }

    /** 受控报表 SQL：把 :name 命名占位改写为 MyBatis #{p_name} 绑定占位 */
    private static String toMyBatisSql(String sql) {
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile(":([A-Za-z_][A-Za-z0-9_]*)").matcher(sql);
        StringBuilder sb = new StringBuilder(sql.length() + 32);
        int last = 0;
        while (m.find()) {
            sb.append(sql, last, m.start());
            sb.append("#{p_").append(m.group(1)).append('}');
            last = m.end();
        }
        sb.append(sql, last, sql.length());
        return sb.toString();
    }

    private static String stripTrailingSemicolon(String sql) {
        String s = sql == null ? "" : sql.trim();
        while (s.endsWith(";")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        return s;
    }

    /**
     * 导出门户报表 CSV（UTF-8 BOM）。
     */
    @GetMapping("/reports/{defCode}/export")
    @Operation(summary = "导出门户报表 CSV")
    public org.springframework.http.ResponseEntity<byte[]> reportExport(
            @PathVariable String defCode, @RequestParam Map<String, Object> params) {
        String vdId = scope.requireVdId();
        if (!PORTAL_REPORTS.containsKey(defCode)) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "门户报表不存在: " + defCode);
        }
        List<Map<String, Object>> defs = portalMapper.selectRptDefinitionSql(defCode);
        if (defs.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表未注册或已停用: " + defCode);
        }
        String sqlText = stripTrailingSemicolon(String.valueOf(defs.get(0).get("SqlText")));
        Map<String, Object> bindParams = buildPortalReportParams(vdId, params);
        bindParams.put("sql", toMyBatisSql(sqlText));
        bindParams.put("limit", 50000);
        List<Map<String, Object>> rows = PortalReportRunner.export(bindParams);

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
                .header(
                        org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + filename)
                .contentType(
                        new org.springframework.http.MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                .body(outBytes);
    }

    // ==================== 样衣协同（原 VD/SampleCut、SamplePaper、SampleSecProcess、SampleTailor） ====================

    /** 样衣工序定义：process path -> 表名 / 完成日期列映射由各方法显式写出，避免动态表名拼接 */
    private record SampleKind(String key, String table, String idAlias, String completeColumn) {}

    private static final SampleKind SAMPLE_CUT =
            new SampleKind("cut", "DS_SampleCut", "sampleCutId", "CutCompleteDate");
    private static final SampleKind SAMPLE_PAPER =
            new SampleKind("paper", "DS_SamplePaper", "samplePaperId", "CompleteDate");
    private static final SampleKind SAMPLE_SEC =
            new SampleKind("sec-process", "DS_SampleSecProcess", "sampleSecProcessId", "CompleteDate");
    private static final SampleKind SAMPLE_TAILOR =
            new SampleKind("tailor", "DS_SampleTailor", "sampleTailorId", "CompleteDate");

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
        String keywordFilter = StringUtils.hasText(keyword) ? keyword : null;
        long total = portalMapper.countSampleTasks(k.key(), vdId, keywordFilter);
        List<Map<String, Object>> records =
                portalMapper.selectSampleTasks(k.key(), vdId, keywordFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("kind", k.key());
        out.put("records", records);
        out.put("total", total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    /** 新增样衣工序填报 */
    @PostMapping("/sample-tasks/{kind}")
    @Operation(summary = "新增样衣工序填报")
    public Result<Map<String, Object>> createSampleTask(
            @PathVariable String kind, @RequestBody Map<String, Object> body) {
        SampleKind k = sampleKind(kind);
        String vdId = scope.requireVdId();
        String sampleOrderId = str(body.get("sampleOrderId"));
        requireOwnedSampleOrder(sampleOrderId, vdId);
        if (portalMapper.countSampleTaskByOrder(k.key(), sampleOrderId) > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "您好，数据已有更新，请先刷新页面，再操作！");
        }
        if (SAMPLE_SEC.key().equals(k.key())) {
            body = resolveSecProcessVendors(body);
        }
        String id = java.util.UUID.randomUUID().toString();
        String user = currentUserName();
        switch (k.key()) {
            case "paper" -> portalMapper.insertSamplePaper(
                    id,
                    sampleOrderId,
                    dt(body.get("receiveLayoutDate")),
                    str(body.get("paperUser")),
                    str(body.get("paperCategory")),
                    intVal(body.get("paperNum")),
                    dbl(body.get("paparCoefficient")),
                    str(body.get("paperRemark")),
                    user);
            case "tailor" -> portalMapper.insertSampleTailor(
                    id,
                    sampleOrderId,
                    dt(body.get("receiveEmbroiderDate")),
                    dt(body.get("tailorDate")),
                    str(body.get("tailorUser")),
                    intVal(body.get("completeNum")),
                    dbl(body.get("tailorUnitPrice")),
                    dt(body.get("toCostDate")),
                    dt(body.get("toDesignDate")),
                    str(body.get("tailorRemark")),
                    user);
            case "sec-process" -> {
                body = resolveSecProcessVendors(body);
                portalMapper.insertSampleSecProcess(
                        id,
                        sampleOrderId,
                        dt(body.get("receiveDraftDesignDate")),
                        str(body.get("merchandiser")),
                        str(body.get("processVdId")),
                        str(body.get("processVdId2")),
                        dbl(body.get("processPrice")),
                        dbl(body.get("processPrice2")),
                        str(body.get("processCategory")),
                        dt(body.get("sendDate")),
                        dt(body.get("sendDate2")),
                        dt(body.get("takeBackdDate")),
                        dt(body.get("takeBackdDate2")),
                        dbl(body.get("merchandiserPrice")),
                        dbl(body.get("merchandiserPrice2")),
                        str(body.get("processRemark")),
                        user);
            }
            default -> portalMapper.insertSampleCut(
                    id,
                    sampleOrderId,
                    dt(body.get("mtrCompleteDate")),
                    dt(body.get("dosingCompleteDate")),
                    str(body.get("dosingUser")),
                    str(body.get("cutUser")),
                    intVal(body.get("cutNum")),
                    str(body.get("delayReason")),
                    str(body.get("cutRemark")),
                    user);
        }
        return Result.ok(Map.of(k.idAlias(), id, "sampleOrderId", sampleOrderId));
    }

    /** 编辑样衣工序填报（已完成不可编辑） */
    @PutMapping("/sample-tasks/{kind}/{id}")
    @Operation(summary = "编辑样衣工序填报")
    public Result<Map<String, Object>> updateSampleTask(
            @PathVariable String kind, @PathVariable String id, @RequestBody Map<String, Object> body) {
        SampleKind k = sampleKind(kind);
        String vdId = scope.requireVdId();
        Map<String, Object> row = requireOwnedSampleProcessRow(k, id, vdId);
        requireNotCompleted(row);
        String user = currentUserName();
        switch (k.key()) {
            case "paper" -> portalMapper.updateSamplePaper(
                    id,
                    dt(body.get("receiveLayoutDate")),
                    str(body.get("paperUser")),
                    str(body.get("paperCategory")),
                    intVal(body.get("paperNum")),
                    dbl(body.get("paparCoefficient")),
                    str(body.get("paperRemark")),
                    user);
            case "tailor" -> portalMapper.updateSampleTailor(
                    id,
                    dt(body.get("receiveEmbroiderDate")),
                    dt(body.get("tailorDate")),
                    str(body.get("tailorUser")),
                    intVal(body.get("completeNum")),
                    dbl(body.get("tailorUnitPrice")),
                    dt(body.get("toCostDate")),
                    dt(body.get("toDesignDate")),
                    str(body.get("tailorRemark")),
                    user);
            case "sec-process" -> {
                body = resolveSecProcessVendors(body);
                boolean saveAndFinish = "1".equals(str(body.get("saveFlag")));
                if (saveAndFinish) {
                    portalMapper.updateSampleSecProcessAndFinish(
                            id,
                            dt(body.get("receiveDraftDesignDate")),
                            str(body.get("merchandiser")),
                            str(body.get("processVdId")),
                            str(body.get("processVdId2")),
                            dbl(body.get("processPrice")),
                            dbl(body.get("processPrice2")),
                            str(body.get("processCategory")),
                            dt(body.get("sendDate")),
                            dt(body.get("sendDate2")),
                            dt(body.get("takeBackdDate")),
                            dt(body.get("takeBackdDate2")),
                            dbl(body.get("merchandiserPrice")),
                            dbl(body.get("merchandiserPrice2")),
                            str(body.get("processRemark")),
                            user,
                            user);
                } else {
                    portalMapper.updateSampleSecProcess(
                            id,
                            dt(body.get("receiveDraftDesignDate")),
                            str(body.get("merchandiser")),
                            str(body.get("processVdId")),
                            str(body.get("processVdId2")),
                            dbl(body.get("processPrice")),
                            dbl(body.get("processPrice2")),
                            str(body.get("processCategory")),
                            dt(body.get("sendDate")),
                            dt(body.get("sendDate2")),
                            dt(body.get("takeBackdDate")),
                            dt(body.get("takeBackdDate2")),
                            dbl(body.get("merchandiserPrice")),
                            dbl(body.get("merchandiserPrice2")),
                            str(body.get("processRemark")),
                            user);
                }
            }
            default -> portalMapper.updateSampleCut(
                    id,
                    dt(body.get("mtrCompleteDate")),
                    dt(body.get("dosingCompleteDate")),
                    str(body.get("dosingUser")),
                    str(body.get("cutUser")),
                    intVal(body.get("cutNum")),
                    str(body.get("delayReason")),
                    str(body.get("cutRemark")),
                    user);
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
        Map<String, Object> state =
                switch (k.key()) {
                    case "paper" -> {
                        portalMapper.completeSamplePaper(user, id);
                        yield portalMapper.selectSamplePaperState(id);
                    }
                    case "tailor" -> {
                        portalMapper.completeSampleTailor(user, id);
                        yield portalMapper.selectSampleTailorState(id);
                    }
                    case "sec-process" -> {
                        portalMapper.completeSampleSecProcess(user, id);
                        yield portalMapper.selectSampleSecProcessState(id);
                    }
                    default -> {
                        portalMapper.completeSampleCut(user, id);
                        yield portalMapper.selectSampleCutState(id);
                    }
                };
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
        portalMapper.deleteSampleSecProcess(id);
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
        List<Map<String, Object>> rows = portalMapper.selectSampleOrderById(sampleOrderId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到样衣数据");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("DevelopVdId")));
        return rows.get(0);
    }

    /** 按工序记录 Id 校验归属（经样衣工单 DevelopVdId） */
    private Map<String, Object> requireOwnedSampleProcessRow(SampleKind k, String id, String vdId) {
        List<Map<String, Object>> rows = portalMapper.selectSampleProcessRow(k.key(), id);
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
        String shortName =
                shortNameObj == null ? null : String.valueOf(shortNameObj).trim();
        String vdId = processVdId;
        if (StringUtils.hasText(shortName)) {
            List<Map<String, Object>> rows = portalMapper.selectVendorByShortName(shortName);
            if (rows.isEmpty()) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, String.format("找不到%s【%s】！", label, shortName));
            }
            if (!"加工商".equals(str(rows.get(0).get("VdCategory")))) {
                throw new BizException(
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        String.format("%s【%s】不合法，请选择供应商分类为“加工商”的加工厂！", label, shortName));
            }
            return str(rows.get(0).get("Id"));
        }
        if (!StringUtils.hasText(vdId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, label + "不能为空！");
        }
        List<Map<String, Object>> rows = portalMapper.selectVendorById(vdId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, String.format("找不到%s【%s】！", label, vdId));
        }
        if (!"加工商".equals(str(rows.get(0).get("VdCategory")))) {
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION,
                    String.format(
                            "%s【%s】不合法，请选择供应商分类为“加工商”的加工厂！",
                            label, str(rows.get(0).get("VdShortName"))));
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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countOddMtrInsByVd(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectOddMtrInsByVd(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
        out.put("page", safePage);
        out.put("size", safeSize);
        return Result.ok(out);
    }

    @PostMapping("/odd-mtr-ins")
    @Operation(summary = "新增余料入库单")
    public Result<Map<String, Object>> createOddMtrIn(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        if (portalMapper.countVendorById(vdId) == 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "您当前登录账号不是供应商账号，请确认后再新增！");
        }
        String headId = java.util.UUID.randomUUID().toString();
        String orderNum = orderNumGenerator.next(
                com.easywing.platform.scm.production.service.PortalOrderNumGenerator.CAT_ODD_MTR_IN);
        portalMapper.insertOddMtrInHeader(
                headId, vdId, orderNum, str(body == null ? null : body.get("remark")), currentUserName());
        return Result.ok(Map.of("headId", headId, "orderNum", orderNum, "vdId", vdId));
    }

    @PutMapping("/odd-mtr-ins/{headId}")
    @Operation(summary = "编辑余料入库单")
    public Result<Void> updateOddMtrIn(@PathVariable String headId, @RequestBody Map<String, Object> body) {
        Map<String, Object> row = requireOwnedOddHeader(headId);
        requireAuditEditable(row.get("auditStatus"), "编辑");
        portalMapper.updateOddMtrInRemark(str(body == null ? null : body.get("remark")), currentUserName(), headId);
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/odd-mtr-ins/{headId}")
    @Operation(summary = "删除余料入库单")
    public Result<Void> deleteOddMtrIn(@PathVariable String headId) {
        Map<String, Object> row = requireOwnedOddHeader(headId);
        requireAuditEditable(row.get("auditStatus"), "删除");
        portalMapper.deleteOddMtrInLinesByHead(headId);
        portalMapper.deleteOddMtrInHeader(headId);
        return Result.ok();
    }

    @GetMapping("/odd-mtr-ins/{headId}/lines")
    @Operation(summary = "余料入库明细")
    public Result<List<Map<String, Object>>> oddMtrInLines(@PathVariable String headId) {
        requireOwnedOddHeader(headId);
        return Result.ok(portalMapper.selectOddMtrInLines(headId));
    }

    @PostMapping("/odd-mtr-ins/{headId}/lines")
    @Operation(summary = "新增余料入库明细")
    public Result<Map<String, Object>> createOddMtrInLine(
            @PathVariable String headId, @RequestBody Map<String, Object> body) {
        Map<String, Object> header = requireOwnedOddHeader(headId);
        requireAuditEditable(header.get("auditStatus"), "编辑");
        String mtrCodeId = str(body.get("mtrCodeId"));
        String warehouseId = str(body.get("warehouseId"));
        if (!StringUtils.hasText(mtrCodeId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码必填");
        }
        if (portalMapper.countOddMtrInLine(headId, mtrCodeId, warehouseId) > 0) {
            throw new BizException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format(
                            "出库单号【%s】，物料编码【%s】，库位【%s】已存在，不可以重复添加！",
                            header.get("orderNum"), itemCodeOf(mtrCodeId), warehouseNameOf(warehouseId)));
        }
        String lineId = java.util.UUID.randomUUID().toString();
        portalMapper.insertOddMtrInLine(
                lineId,
                headId,
                str(body.get("mtrOutOrderNum")),
                mtrCodeId,
                dbl(body.get("inQty")),
                warehouseId,
                str(body.get("remark")),
                currentUserName());
        return Result.ok(Map.of("lineId", lineId, "headId", headId));
    }

    @PutMapping("/odd-mtr-ins/{headId}/lines/{lineId}")
    @Operation(summary = "编辑余料入库明细")
    public Result<Void> updateOddMtrInLine(
            @PathVariable String headId, @PathVariable String lineId, @RequestBody Map<String, Object> body) {
        Map<String, Object> header = requireOwnedOddHeader(headId);
        requireAuditEditable(header.get("auditStatus"), "编辑");
        Map<String, Object> line = requireOddLine(headId, lineId);
        String mtrCodeId = str(body.get("mtrCodeId"));
        String warehouseId = str(body.get("warehouseId"));
        if (portalMapper.countOddMtrInLineExcluding(headId, mtrCodeId, warehouseId, lineId) > 0) {
            throw new BizException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format(
                            "出库单号【%s】，物料编码【%s】，库位【%s】已存在，不可以重复添加！",
                            header.get("orderNum"), itemCodeOf(mtrCodeId), warehouseNameOf(warehouseId)));
        }
        portalMapper.updateOddMtrInLine(
                str(body.get("mtrOutOrderNum")),
                mtrCodeId,
                dbl(body.get("inQty")),
                warehouseId,
                str(body.get("remark")),
                currentUserName(),
                lineId);
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/odd-mtr-ins/{headId}/lines/{lineId}")
    @Operation(summary = "删除余料入库明细")
    public Result<Void> deleteOddMtrInLine(@PathVariable String headId, @PathVariable String lineId) {
        Map<String, Object> header = requireOwnedOddHeader(headId);
        requireAuditEditable(header.get("auditStatus"), "删除");
        requireOddLine(headId, lineId);
        portalMapper.deleteOddMtrInLine(lineId);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedOddHeader(String headId) {
        String vdId = scope.requireVdId();
        if (!StringUtils.hasText(headId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "HeadId必填");
        }
        List<Map<String, Object>> rows = portalMapper.selectOddMtrInHeader(headId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("vdId")));
        return rows.get(0);
    }

    private Map<String, Object> requireOddLine(String headId, String lineId) {
        List<Map<String, Object>> rows = portalMapper.selectOddMtrInLine(lineId, headId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        return rows.get(0);
    }

    private String itemCodeOf(String mtrCodeId) {
        if (!StringUtils.hasText(mtrCodeId)) {
            return "";
        }
        List<String> r = portalMapper.selectItemCodeById(mtrCodeId);
        return r.isEmpty() || r.get(0) == null ? mtrCodeId : r.get(0);
    }

    private String warehouseNameOf(String warehouseId) {
        if (!StringUtils.hasText(warehouseId)) {
            return "";
        }
        List<String> r = portalMapper.selectWarehouseNameById(warehouseId);
        return r.isEmpty() || r.get(0) == null ? warehouseId : r.get(0);
    }

    private static void requireAuditEditable(Object status, String action) {
        Integer v = null;
        if (status instanceof Number n) {
            v = n.intValue();
        } else if (status != null && StringUtils.hasText(String.valueOf(status))) {
            try {
                v = Integer.valueOf(String.valueOf(status).trim());
            } catch (RuntimeException ignored) {
                v = null;
            }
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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countExceptions(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectExceptions(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        portalMapper.insertException(
                id,
                lineId,
                dt(body.get("exceptionDate")),
                type,
                str(body.get("mtrCodeId")),
                str(body.get("vdMtrId")),
                str(body.get("exceptionDesc")),
                str(body.get("remark")),
                currentUserName());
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
        portalMapper.updateException(
                id,
                lineId,
                dt(body.get("exceptionDate")),
                type,
                str(body.get("mtrCodeId")),
                str(body.get("vdMtrId")),
                str(body.get("exceptionDesc")),
                str(body.get("remark")),
                currentUserName());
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
        portalMapper.completeException(id, user, currentUserName());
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
        portalMapper.deleteException(id);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedProductLine(String lineId, String vdId) {
        if (!StringUtils.hasText(lineId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "制单行不能为空");
        }
        List<Map<String, Object>> rows = portalMapper.selectProductLineWithHeader(lineId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该制单数据");
        }
        assertOrderOwnedByVd(str(rows.get(0).get("orderNum")), vdId);
        return rows.get(0);
    }

    private Map<String, Object> requireOwnedException(String id, String vdId) {
        List<Map<String, Object>> rows = portalMapper.selectExceptionOwned(id);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据");
        }
        assertOrderOwnedByVd(portalMapper.selectExceptionOrderNum(id), vdId);
        return rows.get(0);
    }

    private void validateExceptionDuplicate(Map<String, Object> line, String type, String mtrCodeId, String selfId) {
        String lineId = str(line.get("lineId"));
        String orderNum = str(line.get("orderNum"));
        String itemSkc = "";
        String itemSkcId = str(line.get("itemSkcId"));
        if (StringUtils.hasText(itemSkcId)) {
            List<String> r = portalMapper.selectItemSkcById(itemSkcId);
            if (!r.isEmpty() && r.get(0) != null) {
                itemSkc = r.get(0);
            }
        }
        String itemCode = StringUtils.hasText(mtrCodeId) ? itemCodeOf(mtrCodeId) : "";
        Integer exists;
        if (!StringUtils.hasText(type)) {
            if (portalMapper.countExceptionNoType(lineId, selfId) > 0) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS, String.format("制单号【%s】，SKC【%s】不可重复添加！", orderNum, itemSkc));
            }
            return;
        }
        if ("面料".equals(type) || "辅料".equals(type)) {
            if (portalMapper.countExceptionMaterial(lineId, type, mtrCodeId, selfId) > 0) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format(
                                "制单号【%s】，SKC【%s】，异常类型【%s】，物料编码【%s】已存在，不可重复添加！", orderNum, itemSkc, type, itemCode));
            }
            return;
        }
        if (portalMapper.countExceptionOther(lineId, type, selfId) > 0) {
            throw new BizException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countApplyStorageDates(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectApplyStorageDates(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        portalMapper.insertApplyStorageDate(id, lineId, applyDate, str(body.get("remark")), currentUserName());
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
        portalMapper.updateApplyStorageDate(id, lineId, applyDate, str(body.get("remark")), currentUserName());
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/apply-storage-dates/{id}")
    @Operation(summary = "删除确认合约货期")
    public Result<Void> deleteApplyStorageDate(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedApplyStorageDate(id, vdId);
        requireAuditEditable(old.get("auditStatus"), "删除");
        portalMapper.deleteApplyStorageDate(id);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedApplyStorageDate(String id, String vdId) {
        List<Map<String, Object>> rows = portalMapper.selectApplyStorageDateOwned(id, vdId);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        return rows.get(0);
    }

    private java.time.LocalDateTime validateApplyStorageDate(
            Map<String, Object> line, java.time.LocalDateTime applyDate, String selfId) {
        if (applyDate == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "确认合约货期不能为空！");
        }
        java.time.LocalDateTime orderDate = toLocalDateTime(line == null ? null : line.get("createDate"));
        if (orderDate != null && applyDate.toLocalDate().isBefore(orderDate.toLocalDate())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "确认合约货期不能小于订单创建日期，请检查是否填写错误！");
        }
        if (orderDate != null
                && applyDate.toLocalDate().isAfter(orderDate.toLocalDate().plusDays(250))) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "确认合约货期过长，请检查是否填写错误！");
        }
        String lineId = str(line.get("lineId"));
        if (portalMapper.countStorageOrderLineByLineId(lineId) > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "已有入库，无法操作！");
        }
        if (portalMapper.countDuplicateApplyStorageDate(lineId, selfId) > 0) {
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
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum : null;
        long total = portalMapper.countApplyCloseDates(vdId, orderNumFilter);
        List<Map<String, Object>> records =
                portalMapper.selectApplyCloseDates(vdId, orderNumFilter, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        portalMapper.insertApplyPoCloseDate(
                id,
                str(head.get("headId")),
                dt(body.get("applyCloseDate")),
                str(body.get("remark")),
                currentUserName());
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
        portalMapper.updateApplyPoCloseDate(
                id,
                str(head.get("headId")),
                dt(body.get("applyCloseDate")),
                str(body.get("remark")),
                currentUserName());
        return Result.ok();
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/apply-close-dates/{id}")
    @Operation(summary = "删除申请关单")
    public Result<Void> deleteApplyCloseDate(@PathVariable String id) {
        String vdId = scope.requireVdId();
        Map<String, Object> old = requireOwnedApplyCloseDate(id, vdId);
        requireAuditEditable(old.get("auditStatus"), "删除");
        portalMapper.deleteApplyPoCloseDate(id);
        return Result.ok();
    }

    private Map<String, Object> requireOwnedApplyCloseDate(String id, String vdId) {
        List<Map<String, Object>> rows = portalMapper.selectApplyCloseDateOwned(id, vdId);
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
        List<Map<String, Object>> heads = portalMapper.selectPoHeaderByOrderNum(orderNum);
        if (heads.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到当前制单号数据");
        }
        java.time.LocalDateTime applyDate = dt(body.get("applyCloseDate"));
        if (applyDate == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "申请关单日期不能为空");
        }
        if (portalMapper.countAccountLineByOrderNum(orderNum) > 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "当前制单已生成结算单，无法操作");
        }
        Object acct = heads.get(0).get("acctStatus");
        boolean settled = acct instanceof Boolean b ? b : (acct instanceof Number n && n.intValue() != 0);
        if (settled) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "当前制单已结算，无法操作");
        }
        assertOrderOwnedByVd(orderNum, vdId);

        java.time.LocalDateTime maxReq = portalMapper.selectMaxReqDateByOrderNum(orderNum);
        if (maxReq != null && !applyDate.toLocalDate().isAfter(maxReq.toLocalDate())) {
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION, String.format("申请关单日期 必须大于 要求合约货期【%s】", maxReq.toLocalDate()));
        }

        String headId = str(heads.get(0).get("headId"));
        if (portalMapper.countActiveApplyPoCloseDate(headId, selfId) > 0) {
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
        return Result.ok(portalMapper.selectInvoiceInfosByVd(vdId));
    }

    @PostMapping("/invoice-infos")
    @Operation(summary = "新增或保存供应商发票抬头")
    public Result<Map<String, Object>> saveInvoiceInfo(@RequestBody Map<String, Object> body) {
        String vdId = scope.requireVdId();
        String id = str(body.get("id"));
        if (StringUtils.hasText(id)) {
            return Result.ok(updateInvoiceInfo(id, body, vdId));
        }
        List<String> existing = portalMapper.selectInvoiceIdsByVd(vdId);
        if (!existing.isEmpty()) {
            return Result.ok(updateInvoiceInfo(existing.get(0), body, vdId));
        }
        String newId = java.util.UUID.randomUUID().toString();
        portalMapper.insertInvoiceInfo(
                newId,
                vdId,
                str(body.get("invoiceTitle")),
                boolVal(body.get("isEnabled"), true),
                str(body.get("remark")),
                currentUserName());
        return Result.ok(Map.of("id", newId, "vdId", vdId));
    }

    @PutMapping("/invoice-infos/{id}")
    @Operation(summary = "编辑供应商发票抬头")
    public Result<Map<String, Object>> updateInvoiceInfo(
            @PathVariable String id, @RequestBody Map<String, Object> body) {
        return Result.ok(updateInvoiceInfo(id, body, scope.requireVdId()));
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/invoice-infos/{id}")
    @Operation(summary = "删除供应商发票抬头")
    public Result<Void> deleteInvoiceInfo(@PathVariable String id) {
        String vdId = scope.requireVdId();
        List<String> owners = portalMapper.selectInvoiceInfoOwner(id);
        if (owners.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未添加抬头数据，不能删除");
        }
        scope.assertOwnedByCurrentVd(owners.get(0));
        portalMapper.deleteInvoiceInfo(id);
        return Result.ok();
    }

    private Map<String, Object> updateInvoiceInfo(String id, Map<String, Object> body, String vdId) {
        List<String> owners = portalMapper.selectInvoiceInfoOwner(id);
        List<Map<String, Object>> rows = owners.isEmpty() ? List.of() : List.of(Map.of("VdId", owners.get(0)));
        if (rows.isEmpty()) {
            String newId = java.util.UUID.randomUUID().toString();
            portalMapper.insertInvoiceInfoWithModify(
                    newId,
                    vdId,
                    str(body.get("invoiceTitle")),
                    boolVal(body.get("isEnabled"), true),
                    str(body.get("remark")),
                    currentUserName(),
                    currentUserName());
            return Map.of("id", newId, "vdId", vdId);
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("VdId")));
        portalMapper.updateInvoiceInfo(
                id,
                str(body.get("invoiceTitle")),
                boolVal(body.get("isEnabled"), true),
                str(body.get("remark")),
                currentUserName());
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
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        String vdId = scope.requireVdId();
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        long total = portalMapper.countMaterialReviewsByVd(vdId);
        List<Map<String, Object>> records =
                portalMapper.selectMaterialReviewsByVd(vdId, safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("records", records);
        out.put("total", total);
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
        List<Map<String, Object>> rows = portalMapper.selectMaterialReviewById(id);
        if (rows.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "没有找到对应的评审记录");
        }
        scope.assertOwnedByCurrentVd(str(rows.get(0).get("VdId")));
        Object audit = rows.get(0).get("AuditStatus");
        boolean reaudit = audit instanceof Number n && n.intValue() == 3;
        if (reaudit) {
            // 原系统：已通过后编辑会自动反审；此处退回待提交状态等待重审
            portalMapper.updateMaterialReviewReaudit(
                    id, newCycle, start, end, str(body.get("remark")), currentUserName());
        } else {
            portalMapper.updateMaterialReview(id, newCycle, start, end, str(body.get("remark")), currentUserName());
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
