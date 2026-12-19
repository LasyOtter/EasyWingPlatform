package com.easywing.platform.scm.production.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.mapper.ProductionLookupMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 产能实时监控（原 {@code PDC/CapacityMonitor}）。
 * <p>口径移植原 C#：按月区间汇总各工厂「已分配下单数」与天产能/月产能，
 * 逐日展开剩余产能、已分配产能与占比，合计行与原视图一致。
 * 数据源：{@code PDC_OrderAllot + PO_ProductHeader/Line + VD_Vendor + PLN_ItemPoVd}。
 */
@RestController
@RequestMapping("/api/v1/capacity-monitor")
@Tag(name = "产能实时监控")
public class CapacityMonitorController {

    private final ProductionLookupMapper lookupMapper;

    public CapacityMonitorController(ProductionLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    private static Object valueOf(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private static double num(Object v) {
        if (v == null) return 0;
        if (v instanceof Number n) return n.doubleValue();
        return Double.parseDouble(v.toString());
    }

    @GetMapping
    @Operation(summary = "产能监控（月份区间 + 展示类型：1剩余/2已分配/3占比）")
    public Result<Map<String, Object>> monitor(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beginDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") String showDataType,
            @RequestParam(required = false) String vdShortName) {

        LocalDate begin = beginDate.withDayOfMonth(1);
        LocalDate end = endDate.withDayOfMonth(1).plusMonths(1);
        if (!end.isAfter(begin)) {
            throw new BizException(ErrorCode.INVALID_PARAMETER, "月份区间不能为空");
        }
        String type = "2".equals(showDataType) || "3".equals(showDataType) ? showDataType : "1";

        // 已分配：订单分配工厂 × 合约货期日 汇总下单数（已审 3、生产中 1/2、行正常）
        String vdFilter = StringUtils.hasText(vdShortName) ? vdShortName.trim() : null;
        java.time.LocalDateTime beginTs = begin.atStartOfDay();
        java.time.LocalDateTime endTs = end.atStartOfDay();
        List<Map<String, Object>> dayRows = lookupMapper.selectCapacityDayAllocated(beginTs, endTs, vdFilter);

        // 月产能计划
        List<Map<String, Object>> mthRows = lookupMapper.selectCapacityMonthPlans(beginTs, endTs, vdFilter);

        // 工厂产能参数（有日产能或当月有分配的工厂才展示，原口径）
        Map<String, Map<String, Object>> vendors = new TreeMap<>();
        for (Map<String, Object> r : lookupMapper.selectCapacityVendors()) {
            vendors.put((String) valueOf(r, "vdId"), r);
        }
        for (Map<String, Object> r : dayRows) {
            String vdId = (String) valueOf(r, "vdId");
            vendors.computeIfAbsent(vdId, id -> {
                List<Map<String, Object>> x = lookupMapper.selectCapacityVendorById(id);
                return x.isEmpty() ? null : x.get(0);
            });
        }
        vendors.values().removeIf(java.util.Objects::isNull);

        Map<String, Map<String, Double>> allocatedByVdDate = new TreeMap<>();
        for (Map<String, Object> r : dayRows) {
            allocatedByVdDate
                    .computeIfAbsent((String) valueOf(r, "vdId"), k -> new TreeMap<>())
                    .put(valueOf(r, "reqDate").toString(), num(valueOf(r, "poQty")));
        }
        Map<String, Map<String, Double>> monthlyByVdMonth = new TreeMap<>();
        for (Map<String, Object> r : mthRows) {
            monthlyByVdMonth
                    .computeIfAbsent((String) valueOf(r, "vdId"), k -> new TreeMap<>())
                    .put(valueOf(r, "planDate").toString().substring(0, 7), num(valueOf(r, "mthCapacityQty")));
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (YearMonth ym = YearMonth.from(begin); !ym.atDay(1).isAfter(end.minusDays(1)); ym = ym.plusMonths(1)) {
            String monthKey = ym.toString();
            for (Map.Entry<String, Map<String, Object>> ve : vendors.entrySet()) {
                String vdId = ve.getKey();
                Map<String, Double> byDate = allocatedByVdDate.getOrDefault(vdId, Map.of());
                boolean hasAllot = byDate.keySet().stream().anyMatch(d -> d.startsWith(monthKey));
                double dayAvg = num(valueOf(ve.getValue(), "dayCapacityAvg"));
                if (!hasAllot && dayAvg <= 0) continue;

                double upRatio = num(valueOf(ve.getValue(), "dayCapacityAvgUpRatio"));
                int dayMax = (int) Math.round(dayAvg + dayAvg * upRatio / 100.0);
                double mthAllot = 0;
                double remainSum = 0;
                double allotSum = 0;
                double maxSum = 0;

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("month", monthKey);
                row.put("vdShortName", valueOf(ve.getValue(), "vdShortName"));
                row.put("dayCapacityAvg", dayAvg);
                row.put("dayCapacityAvgUpRatio", upRatio + "%");
                row.put("dayCapacityAvgMax", dayMax);
                for (int d = 1; d <= ym.lengthOfMonth(); d++) {
                    String date = ym.atDay(d).toString();
                    Double allocated = byDate.get(date);
                    double curMax = dayMax;
                    maxSum += curMax;
                    double remain = allocated == null ? curMax : dayMax - allocated;
                    remainSum += remain;
                    allotSum += allocated == null ? 0 : allocated;
                    Object cell =
                            switch (type) {
                                case "2" -> allocated;
                                case "3" -> allocated == null || dayMax == 0
                                        ? null
                                        : String.format("%.0f%%", allocated * 100.0 / dayMax);
                                default -> allocated == null ? null : remain;
                            };
                    row.put("day" + d, cell);
                }
                mthAllot = allotSum;
                Double mthPlan = monthlyByVdMonth.getOrDefault(vdId, Map.of()).get(monthKey);
                row.put("mthCapacityQtyAllot", mthAllot);
                row.put("mthCapacityQty", mthPlan);
                row.put("mthCapacityQtyRemain", mthPlan == null ? null : mthPlan - mthAllot);
                row.put(
                        "dayDataSum",
                        switch (type) {
                            case "2" -> allotSum;
                            case "3" -> maxSum == 0 ? "0%" : String.format("%.0f%%", allotSum * 100.0 / maxSum);
                            default -> remainSum;
                        });
                rows.add(row);
            }
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("beginDate", begin);
        out.put("endDate", end.minusDays(1));
        out.put("showDataType", type);
        out.put("rows", rows);
        out.put("total", rows.size());
        return Result.ok(out);
    }
}
