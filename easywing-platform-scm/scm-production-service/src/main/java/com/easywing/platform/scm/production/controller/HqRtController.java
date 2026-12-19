package com.easywing.platform.scm.production.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.mapper.ProductionLookupMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 货期实时跟进表（原 {@code PDC/HqRt}，数据源视图 {@code V_PDC_HqRt}）。
 * <p>新库无该视图：按视图口径用 {@code PO_ProductLine + PO_ProductHeader + DS_ItemSkc}
 * 关联重写，缺货合计按原视图公式「下单数 − 已入库数」计算，低于下单数 85% 入库标记
 * 按原页面筛选（{@code UD85}）。编辑移植原三条状态机限制与异常时长累计规则。
 */
@RestController
@RequestMapping("/api/v1/hq-rt")
@Tag(name = "货期实时跟进")
public class HqRtController {

    private final ProductionLookupMapper lookupMapper;

    public HqRtController(ProductionLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    private static Object valueOf(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static double num(Object v) {
        if (v == null) return 0;
        if (v instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(v.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    /** 缺货合计参考量：按款号(SKC)汇总「下单 − 已入库」，与原视图 S_QH_Total 同口径当页展示 */
    @GetMapping
    @Operation(summary = "货期实时跟进列表（分页，可按未达85%入库/合约货期/下单日期筛选）")
    public Result<PageResult<Map<String, Object>>> list(
            PageQuery query,
            @RequestParam(required = false) String ud85,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reqStorageDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reqStorageDateTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate poCreateDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate poCreateDateTo,
            @RequestParam(required = false) String hqRtScheduleStatus,
            @RequestParam(required = false) String hqRtSampleScheduleStatus,
            @RequestParam(required = false) String vdShortName,
            @RequestParam(required = false) String orderNum) {

        String scheduleStatus = StringUtils.hasText(hqRtScheduleStatus) ? hqRtScheduleStatus.trim() : null;
        String sampleStatus = StringUtils.hasText(hqRtSampleScheduleStatus) ? hqRtSampleScheduleStatus.trim() : null;
        String orderNumFilter = StringUtils.hasText(orderNum) ? orderNum.trim() : null;
        String vdFilter = StringUtils.hasText(vdShortName) ? vdShortName.trim() : null;
        java.time.LocalDateTime reqFrom = reqStorageDateFrom == null ? null : reqStorageDateFrom.atStartOfDay();
        java.time.LocalDateTime reqTo =
                reqStorageDateTo == null ? null : reqStorageDateTo.plusDays(1).atStartOfDay();
        java.time.LocalDateTime poFrom = poCreateDateFrom == null ? null : poCreateDateFrom.atStartOfDay();
        java.time.LocalDateTime poTo =
                poCreateDateTo == null ? null : poCreateDateTo.plusDays(1).atStartOfDay();
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();

        long total = lookupMapper.countHqRtRows(
                ud85, reqFrom, reqTo, poFrom, poTo, scheduleStatus, sampleStatus, vdFilter, orderNumFilter);
        List<Map<String, Object>> rows = lookupMapper.selectHqRtRows(
                ud85,
                reqFrom,
                reqTo,
                poFrom,
                poTo,
                scheduleStatus,
                sampleStatus,
                vdFilter,
                orderNumFilter,
                pageSize,
                (pageNum - 1) * pageSize);

        // 补算缺货与未达比例（原视图 S_QH_Total = 下单 - 入库；真实裁剪/预约细项待对应单据落库后另行 joining）
        for (Map<String, Object> r : rows) {
            double poQty = num(valueOf(r, "poQty"));
            double storageQty = num(valueOf(r, "storageQty"));
            r.put("poQtyUnCpl", poQty - storageQty);
            r.put("sQhTotal", poQty - storageQty);
            r.put("storageOntimePer", poQty > 0 ? (storageQty * 100.0 / poQty) : 0);
            // cutQty 已由裁剪单汇总，别再置 0：若为空补 0
            r.put("reserveQtyOfUnTd", 0);
            r.put("reserveQtyOfUnStorage", 0);
            r.put("tdQtyOfUnStorage", 0);
            // 工厂 / 跟单员：优先取订单分配，否则取抬头
            r.put("vdShortName", vdShortNameOf((String) valueOf(r, "orderNum")));
        }
        return Result.ok(PageResult.of(rows, total));
    }

    private String vdShortNameOf(String orderNum) {
        if (!StringUtils.hasText(orderNum)) return null;
        List<Map<String, Object>> rows = lookupMapper.selectHqRtVendorShortName(orderNum);
        return rows.isEmpty() ? null : (String) valueOf(rows.get(0), "vdShortName");
    }

    /** 编辑请求体（原 HqRt _Edit 的可编辑字段） */
    public record EditRequest(
            String saleCatagory,
            String hqRtScheduleStatus,
            String hqRtExceptionReason,
            String hqRtSampleScheduleStatus,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hqRtReqStorageDate,
            String hqRtRemark) {}

    @PutMapping("/{poLineId}")
    @Operation(summary = "编辑货期跟进（异常只能转异常完成；异常时长按转态时刻累计）")
    public Result<Map<String, Object>> edit(@PathVariable String poLineId, @RequestBody EditRequest req) {
        Map<String, Object> old = lookupMapper.selectHqRtLineById(poLineId).stream()
                .findFirst()
                .orElseThrow(() -> new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到采购行: " + poLineId));

        String oldStatus = (String) valueOf(old, "HqRtScheduleStatus");
        String oldSampleStatus = (String) valueOf(old, "HqRtSampleScheduleStatus");
        if (!java.util.Objects.equals(oldStatus, req.hqRtScheduleStatus())
                && "异常".equals(oldStatus)
                && !"异常完成".equals(req.hqRtScheduleStatus())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "进度状态【异常】只能转变为【异常完成】");
        }
        if (!java.util.Objects.equals(oldSampleStatus, req.hqRtSampleScheduleStatus())
                && "异常".equals(oldSampleStatus)
                && !"异常完成".equals(req.hqRtSampleScheduleStatus())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "生产版状态【异常】只能转变为【异常完成】");
        }

        String headId = (String) valueOf(old, "HeadId");
        LocalDateTime now = LocalDateTime.now();
        String history = (String) valueOf(old, "HqRtReqStorageDateHis");
        LocalDateTime oldReq = toLocalDateTime(valueOf(old, "HqRtReqStorageDate"));
        boolean reqChanged = !java.util.Objects.equals(oldReq, req.hqRtReqStorageDate());

        String newHistory = history;
        if (reqChanged) {
            String line = String.format(
                    "【系统，%s 设置为：%s】",
                    now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    req.hqRtReqStorageDate() == null
                            ? ""
                            : req.hqRtReqStorageDate().toLocalDate());
            newHistory = history == null || history.isBlank() ? line : history + "\n" + line;
        }

        Double spent = toDouble(valueOf(old, "HqRtExceptionTimeSpent"));
        LocalDateTime beginDate = toLocalDateTime(valueOf(old, "HqRtExceptionBeginDate"));
        LocalDateTime newBegin = beginDate;
        LocalDateTime newComplete = null;
        if ("异常".equals(req.hqRtScheduleStatus()) && !"异常".equals(oldStatus)) {
            newBegin = now;
        }
        if ("异常完成".equals(req.hqRtScheduleStatus()) && !"异常完成".equals(oldStatus)) {
            newComplete = now;
            if ("异常".equals(oldStatus) && beginDate != null) {
                double hours = java.time.Duration.between(beginDate, now).toMinutes() / 60.0;
                spent = (spent == null ? 0 : spent) + hours;
            }
        }

        LocalDateTime sampleBegin = toLocalDateTime(valueOf(old, "HqRtSampleExceptionBeginDate"));
        LocalDateTime newSampleBegin = sampleBegin;
        LocalDateTime newSampleComplete = null;
        Double sampleSpent = toDouble(valueOf(old, "HqRtSampleExceptionTimeSpent"));
        if ("异常".equals(req.hqRtSampleScheduleStatus()) && !"异常".equals(oldSampleStatus)) {
            newSampleBegin = now;
        }
        if ("异常完成".equals(req.hqRtSampleScheduleStatus()) && !"异常完成".equals(oldSampleStatus)) {
            newSampleComplete = now;
            if ("异常".equals(oldSampleStatus)) {
                // 生产版异常完成时长 = 完成时间 - 制单创建（商品下单）时间（原 HqRt 口径）
                LocalDateTime poCreate = lookupMapper.selectPoHeaderCreateDate(headId);
                if (poCreate != null) {
                    sampleSpent = java.time.Duration.between(poCreate, now).toMinutes() / 60.0;
                }
            }
        }

        lookupMapper.updateHqRtLine(
                req.hqRtScheduleStatus(),
                req.hqRtExceptionReason(),
                req.hqRtSampleScheduleStatus(),
                req.hqRtReqStorageDate(),
                req.hqRtRemark(),
                newHistory,
                newBegin,
                newComplete,
                spent,
                newSampleBegin,
                newSampleComplete,
                sampleSpent,
                reqChanged ? now : toLocalDateTime(valueOf(old, "HqRtModifyDate")),
                "系统",
                poLineId);

        // 同步更新抬头销售类别（原 _Edit 写 PO_ProductHeader.SaleCatagory）
        if (req.saleCatagory() != null) {
            lookupMapper.updatePoHeaderSaleCatagory(req.saleCatagory(), headId);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("poLineId", poLineId);
        out.put("hqRtScheduleStatus", req.hqRtScheduleStatus());
        out.put("hqRtSampleScheduleStatus", req.hqRtSampleScheduleStatus());
        out.put("hqRtReqStorageDateHis", newHistory);
        out.put("hqRtExceptionTimeSpent", spent);
        out.put("hqRtSampleExceptionTimeSpent", sampleSpent);
        return Result.ok(out);
    }

    private static LocalDateTime toLocalDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDateTime ldt) return ldt;
        if (v instanceof java.sql.Timestamp ts) return ts.toLocalDateTime();
        if (v instanceof java.time.LocalDate ld) return ld.atStartOfDay();
        return LocalDateTime.parse(v.toString().replace(' ', 'T'));
    }

    private static Double toDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        return Double.parseDouble(v.toString());
    }
}
