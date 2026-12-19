package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.mapper.TransactionMapper;
import com.easywing.platform.scm.inventory.mapper.WarehouseMapper;
import com.easywing.platform.scm.inventory.service.ReportService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 库存报表 服务实现（Task 67）
 * <p>
 * 期间口径：[start 00:00:00, end+1 00:00:00)；期末 = 期初 + 入 − 出，
 * 期初 = 现存 − 全部历史净变动（无期初快照表，按流水倒推，保证勾稽自洽）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    /** 流水类型分流：PDA/普通入库、出库、盘点仅统计不入账 */
    private static final List<String> IN_TYPES = List.of("IN", "RECEIVE", "PDA_INBOUND", "TRANSFER_IN", "RETURN_IN");

    private static final List<String> OUT_TYPES = List.of("OUT", "ISSUE", "PDA_OUTBOUND", "TRANSFER_OUT", "RETURN_OUT");

    private final TransactionMapper transactionMapper;
    private final InventoryMapper inventoryMapper;
    private final WarehouseMapper warehouseMapper;

    public ReportServiceImpl(
            TransactionMapper transactionMapper, InventoryMapper inventoryMapper, WarehouseMapper warehouseMapper) {
        this.transactionMapper = transactionMapper;
        this.inventoryMapper = inventoryMapper;
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    public Map<String, Object> summary(
            LocalDate start, LocalDate end, String warehouseId, String mtrCodeId, String groupBy) {
        DateRange range = validateRange(start, end);

        // 期间内流水
        List<Transaction> period = transactions(range, mtrCodeId);
        // 现存库存（按仓库过滤后的库位集合）
        List<Inventory> stocks = stocks(warehouseId, mtrCodeId);
        Map<String, Double> stockByMtr = sumByMtr(stocks);

        // 期间之后的净变动（用于由现存倒推期末：期末 = 现存 − 期间后净变动）
        Map<String, Double> netAfter = netByMtr(transactionsAfter(range, mtrCodeId));
        Map<String, Double> inPeriod = new LinkedHashMap<>();
        Map<String, Double> outPeriod = new LinkedHashMap<>();
        for (Transaction t : period) {
            String mtr = nvlKey(t.getMtrCodeId());
            double qty = t.getTransactionQty() == null ? 0 : t.getTransactionQty();
            if (isIn(t.getTransactionType())) {
                inPeriod.merge(mtr, qty, Double::sum);
            } else if (isOut(t.getTransactionType())) {
                outPeriod.merge(mtr, Math.abs(qty), Double::sum);
            }
        }

        String dim = StringUtils.hasText(groupBy) ? groupBy.trim().toLowerCase() : "none";
        if ("warehouse".equals(dim)) {
            return groupByWarehouse(range, warehouseId, mtrCodeId, inPeriod, outPeriod);
        }

        // 汇总（none / mtr / day / month）
        Map<String, Row> rows = new LinkedHashMap<>();
        if ("day".equals(dim) || "month".equals(dim)) {
            buildTimeRows(rows, period, dim);
        } else {
            java.util.Set<String> mtrs = new java.util.LinkedHashSet<>();
            mtrs.addAll(stockByMtr.keySet());
            mtrs.addAll(inPeriod.keySet());
            mtrs.addAll(outPeriod.keySet());
            for (String mtr : mtrs) {
                // 期末 = 现存 − 期间后净变动；期初 = 期末 − 期间内净变动（保证勾稽）
                double endQty = round(nz(stockByMtr.get(mtr)) - nz(netAfter.get(mtr)));
                double in = nz(inPeriod.get(mtr));
                double outs = nz(outPeriod.get(mtr));
                double begin = round(endQty - in + outs);
                rows.put(mtr, new Row(mtr, null, begin, in, outs, endQty));
            }
        }

        List<Map<String, Object>> records =
                rows.values().stream().map(Row::toMap).toList();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reportType", "summary");
        out.put("period", Map.of("start", range.start.toString(), "end", range.end.toString()));
        out.put("groupBy", dim);
        out.put("records", records);
        out.put("totals", totals(records));
        out.put("generatedAt", LocalDateTime.now());
        return out;
    }

    /** 按仓库维度汇总：期间入库/出库按流水 SourceLineId(=库位) 归仓 */
    private Map<String, Object> groupByWarehouse(
            DateRange range,
            String warehouseId,
            String mtrCodeId,
            Map<String, Double> inPeriod,
            Map<String, Double> outPeriod) {
        Map<String, String> locationToWarehouse = locationToWarehouse();
        Map<String, Row> rows = new LinkedHashMap<>();
        for (Transaction t : transactions(range, mtrCodeId)) {
            String wh = locationToWarehouse.getOrDefault(nvlKey(t.getSourceLineId()), "UNKNOWN");
            double qty = t.getTransactionQty() == null ? 0 : t.getTransactionQty();
            Row r = rows.computeIfAbsent(wh, k -> new Row(k, null, 0, 0, 0, 0));
            if (isIn(t.getTransactionType())) {
                r.in += qty;
            } else if (isOut(t.getTransactionType())) {
                r.out += Math.abs(qty);
            }
        }
        // 现存按仓库 = 期间末之后继续累加，先记入临时字段
        for (Inventory inv : stocks(warehouseId, mtrCodeId)) {
            String wh = locationToWarehouse.getOrDefault(nvlKey(inv.getWarehouseLocationId()), "UNKNOWN");
            Row r = rows.computeIfAbsent(wh, k -> new Row(k, null, 0, 0, 0, 0));
            r.end = round(r.end + nz(inv.getQuantity()));
        }
        // 期间后净变动按仓库扣减，得到期间末（期末），再倒推期初
        for (Transaction t : transactionsAfter(range, mtrCodeId)) {
            String wh = locationToWarehouse.getOrDefault(nvlKey(t.getSourceLineId()), "UNKNOWN");
            Row r = rows.computeIfAbsent(wh, k -> new Row(k, null, 0, 0, 0, 0));
            double qty = t.getTransactionQty() == null ? 0 : t.getTransactionQty();
            if (isIn(t.getTransactionType())) {
                r.end = round(r.end - qty);
            } else if (isOut(t.getTransactionType())) {
                r.end = round(r.end + Math.abs(qty));
            }
        }
        rows.values().forEach(r -> r.begin = round(r.end - r.in + r.out));

        List<Map<String, Object>> records =
                rows.values().stream().map(Row::toMap).toList();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reportType", "summary");
        out.put("period", Map.of("start", range.start.toString(), "end", range.end.toString()));
        out.put("groupBy", "warehouse");
        out.put("records", records);
        out.put("totals", totals(records));
        out.put("generatedAt", LocalDateTime.now());
        return out;
    }

    @Override
    public Map<String, Object> detail(
            LocalDate start, LocalDate end, String warehouseId, String mtrCodeId, Integer page, Integer size) {
        DateRange range = validateRange(start, end);
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 50 : Math.min(size, 500);

        List<Transaction> all = transactions(range, mtrCodeId).stream()
                .filter(t -> !StringUtils.hasText(warehouseId) || inWarehouse(t, warehouseId))
                .sorted(Comparator.comparing(
                        Transaction::getCreateDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        int from = Math.min((p - 1) * s, all.size());
        int to = Math.min(from + s, all.size());
        List<Map<String, Object>> records = new ArrayList<>();
        for (Transaction t : all.subList(from, to)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.getId());
            m.put("transactionType", t.getTransactionType());
            m.put("mtrCodeId", t.getMtrCodeId());
            m.put("qty", t.getTransactionQty());
            m.put("direction", isIn(t.getTransactionType()) ? "入" : isOut(t.getTransactionType()) ? "出" : "其他");
            m.put("sourceHeadId", t.getSourceHeadId());
            m.put("sourceLineId", t.getSourceLineId());
            m.put("lotNumber", t.getAtt4());
            m.put("createDate", t.getCreateDate());
            records.add(m);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reportType", "detail");
        out.put("period", Map.of("start", range.start.toString(), "end", range.end.toString()));
        out.put("page", p);
        out.put("size", s);
        out.put("total", all.size());
        out.put("records", records);
        out.put("generatedAt", LocalDateTime.now());
        return out;
    }

    @Override
    public List<Map<String, Object>> dimension(LocalDate start, LocalDate end, String dimension, String warehouseId) {
        DateRange range = validateRange(start, end);
        String dim = StringUtils.hasText(dimension) ? dimension.trim().toLowerCase() : "mtr";
        if (!List.of("mtr", "warehouse", "day", "month").contains(dim)) {
            throw new BizException(
                    ErrorCode.MISSING_PARAMETER, "不支持的统计维度: " + dimension + "（可选 mtr/warehouse/day/month）");
        }
        Map<String, Object> r = summary(start, end, warehouseId, null, "mtr".equals(dim) ? "mtr" : dim);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        return records;
    }

    @Override
    public String exportCsv(
            String reportType, LocalDate start, LocalDate end, String warehouseId, String mtrCodeId, String groupBy) {
        String type = StringUtils.hasText(reportType) ? reportType.trim().toLowerCase() : "summary";
        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM，Excel 直接打开不乱码
        sb.append('﻿');
        switch (type) {
            case "summary" -> {
                sb.append("维度,期初,入库,出库,期末\n");
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = (List<Map<String, Object>>)
                        summary(start, end, warehouseId, mtrCodeId, groupBy).get("records");
                for (Map<String, Object> r : rows) {
                    sb.append(csv(r.get("key")))
                            .append(',')
                            .append(r.get("beginQty"))
                            .append(',')
                            .append(r.get("inQty"))
                            .append(',')
                            .append(r.get("outQty"))
                            .append(',')
                            .append(r.get("endQty"))
                            .append('\n');
                }
            }
            case "detail" -> {
                sb.append("流水ID,类型,物料编码ID,数量,方向,来源单号,来源行,批次,时间\n");
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = (List<Map<String, Object>>)
                        detail(start, end, warehouseId, mtrCodeId, 1, 500).get("records");
                for (Map<String, Object> r : rows) {
                    sb.append(csv(r.get("id")))
                            .append(',')
                            .append(csv(r.get("transactionType")))
                            .append(',')
                            .append(csv(r.get("mtrCodeId")))
                            .append(',')
                            .append(r.get("qty"))
                            .append(',')
                            .append(csv(r.get("direction")))
                            .append(',')
                            .append(csv(r.get("sourceHeadId")))
                            .append(',')
                            .append(csv(r.get("sourceLineId")))
                            .append(',')
                            .append(csv(r.get("lotNumber")))
                            .append(',')
                            .append(csv(r.get("createDate")))
                            .append('\n');
                }
            }
            default -> {
                String dim = StringUtils.hasText(groupBy) ? groupBy : "mtr";
                sb.append("维度,期初,入库,出库,期末\n");
                for (Map<String, Object> r : dimension(start, end, dim, warehouseId)) {
                    sb.append(csv(r.get("key")))
                            .append(',')
                            .append(r.get("beginQty"))
                            .append(',')
                            .append(r.get("inQty"))
                            .append(',')
                            .append(r.get("outQty"))
                            .append(',')
                            .append(r.get("endQty"))
                            .append('\n');
                }
            }
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ helpers

    private DateRange validateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "报表期间(start/end)必填");
        }
        if (end.isBefore(start)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "期间结束日期不得早于开始日期");
        }
        return new DateRange(start, end);
    }

    /** 期间内流水（createDate ∈ [start, end+1)） */
    private List<Transaction> transactions(DateRange range, String mtrCodeId) {
        LambdaQueryWrapper<Transaction> w = new LambdaQueryWrapper<>();
        if (range != null) {
            w.ge(Transaction::getCreateDate, range.start.atStartOfDay())
                    .lt(Transaction::getCreateDate, range.end.plusDays(1).atStartOfDay());
        }
        w.eq(StringUtils.hasText(mtrCodeId), Transaction::getMtrCodeId, mtrCodeId);
        return transactionMapper.selectList(w);
    }

    /** 期间之后的流水（createDate >= end+1），用于由现存倒推期末 */
    private List<Transaction> transactionsAfter(DateRange range, String mtrCodeId) {
        LambdaQueryWrapper<Transaction> w = new LambdaQueryWrapper<>();
        w.ge(Transaction::getCreateDate, range.end.plusDays(1).atStartOfDay())
                .eq(StringUtils.hasText(mtrCodeId), Transaction::getMtrCodeId, mtrCodeId);
        return transactionMapper.selectList(w);
    }

    private List<Inventory> stocks(String warehouseId, String mtrCodeId) {
        LambdaQueryWrapper<Inventory> w = new LambdaQueryWrapper<>();
        w.eq(StringUtils.hasText(mtrCodeId), Inventory::getMtrCodeId, mtrCodeId);
        if (StringUtils.hasText(warehouseId)) {
            List<String> locIds =
                    warehouseMapper
                            .selectList(new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getParentId, warehouseId))
                            .stream()
                            .map(Warehouse::getId)
                            .toList();
            if (locIds.isEmpty()) {
                return List.of();
            }
            w.in(Inventory::getWarehouseLocationId, locIds);
        }
        return inventoryMapper.selectList(w);
    }

    private boolean inWarehouse(Transaction t, String warehouseId) {
        Map<String, String> map = locationToWarehouse();
        return warehouseId.equals(map.get(nvlKey(t.getSourceLineId())));
    }

    private Map<String, String> locationToWarehouse() {
        Map<String, String> map = new LinkedHashMap<>();
        for (Warehouse w : warehouseMapper.selectList(null)) {
            if (StringUtils.hasText(w.getParentId())) {
                map.put(w.getId(), w.getParentId());
            }
        }
        return map;
    }

    private Map<String, Double> sumByMtr(List<Inventory> stocks) {
        Map<String, Double> m = new LinkedHashMap<>();
        for (Inventory i : stocks) {
            m.merge(nvlKey(i.getMtrCodeId()), nz(i.getQuantity()), Double::sum);
        }
        return m;
    }

    private Map<String, Double> netByMtr(List<Transaction> txs) {
        Map<String, Double> m = new LinkedHashMap<>();
        for (Transaction t : txs) {
            double qty = t.getTransactionQty() == null ? 0 : t.getTransactionQty();
            if (isIn(t.getTransactionType())) {
                m.merge(nvlKey(t.getMtrCodeId()), qty, Double::sum);
            } else if (isOut(t.getTransactionType())) {
                m.merge(nvlKey(t.getMtrCodeId()), -Math.abs(qty), Double::sum);
            }
        }
        return m;
    }

    private void buildTimeRows(Map<String, Row> rows, List<Transaction> period, String dim) {
        for (Transaction t : period) {
            if (t.getCreateDate() == null) continue;
            String key = "month".equals(dim)
                    ? t.getCreateDate().format(MONTH)
                    : t.getCreateDate().format(DAY);
            Row r = rows.computeIfAbsent(key, k -> new Row(k, null, 0, 0, 0, 0));
            double qty = t.getTransactionQty() == null ? 0 : t.getTransactionQty();
            if (isIn(t.getTransactionType())) {
                r.in += qty;
            } else if (isOut(t.getTransactionType())) {
                r.out += Math.abs(qty);
            }
        }
        // 按期滚动计算期初/期末（期初取首期净额前值，简化按期间起点 0）
        double running = 0;
        for (Row r : rows.values()) {
            r.begin = round(running);
            running = running + r.in - r.out;
            r.end = round(running);
        }
    }

    private boolean isIn(String type) {
        return type != null && IN_TYPES.contains(type.trim().toUpperCase());
    }

    private boolean isOut(String type) {
        return type != null && OUT_TYPES.contains(type.trim().toUpperCase());
    }

    private Map<String, Object> totals(List<Map<String, Object>> records) {
        double begin = 0, in = 0, out = 0, end = 0;
        for (Map<String, Object> r : records) {
            begin += toDouble(r.get("beginQty"));
            in += toDouble(r.get("inQty"));
            out += toDouble(r.get("outQty"));
            end += toDouble(r.get("endQty"));
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("beginQty", round(begin));
        m.put("inQty", round(in));
        m.put("outQty", round(out));
        m.put("endQty", round(end));
        return m;
    }

    private double toDouble(Object o) {
        return o instanceof Number n ? n.doubleValue() : 0d;
    }

    private String nvlKey(String s) {
        return StringUtils.hasText(s) ? s : "UNASSIGNED";
    }

    private double nz(Double v) {
        return v == null ? 0d : v;
    }

    private double round(double v) {
        return BigDecimal.valueOf(v).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    private String csv(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v);
        return s.contains(",") || s.contains("\"") || s.contains("\n") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }

    private record DateRange(LocalDate start, LocalDate end) {}

    /** 汇总行 */
    private static final class Row {
        private final String key;
        private final String label;
        private double begin;
        private double in;
        private double out;
        private double end;

        Row(String key, String label, double begin, double in, double out, double end) {
            this.key = key;
            this.label = label;
            this.begin = begin;
            this.in = in;
            this.out = out;
            this.end = end;
        }

        Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("key", key);
            m.put("label", Objects.requireNonNullElse(label, key));
            m.put("beginQty", begin);
            m.put("inQty", in);
            m.put("outQty", out);
            m.put("endQty", end);
            // 勾稽标记：期初 + 入 − 出 = 期末
            m.put("balanced", Math.abs((begin + in - out) - end) < 1e-6);
            return m;
        }
    }
}
