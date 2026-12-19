package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.MtrInfoView;
import com.easywing.platform.scm.inventory.entity.QtyCheckHeader;
import com.easywing.platform.scm.inventory.entity.QtyCheckLine;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.mapper.MtrInfoViewMapper;
import com.easywing.platform.scm.inventory.mapper.QtyCheckHeaderMapper;
import com.easywing.platform.scm.inventory.mapper.QtyCheckLineMapper;
import com.easywing.platform.scm.inventory.service.InventoryService;
import com.easywing.platform.scm.inventory.service.PdaService;
import com.easywing.platform.scm.inventory.service.TransactionService;
import com.easywing.platform.scm.inventory.service.WarehouseService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * PDA 移动作业 服务实现（Task 70）
 * <p>
 * 三条链路全部落到 MTR_Inventory / MTR_Transaction：
 * <ul>
 *   <li>scan：条码 → 物料（MtrCodeId/MtrCode）识别，校验物料启用状态与仓库（库位）匹配；</li>
 *   <li>submit：入库/出库加减库存并写流水（同仓同物料同批次合并累加，满足“重复扫码自动累加”）；</li>
 *   <li>tasks：按仓库库位聚合当前在库物料作为“待作业”任务，并回显今日已提交流水。</li>
 * </ul>
 * 盘点场景写入 MTR_QtyCheckHeader/MTR_QtyCheckLine（实盘数量存 InQty），不改库存。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PdaServiceImpl implements PdaService {

    /** 作业类型 */
    private static final String TYPE_INBOUND = "INBOUND";

    private static final String TYPE_OUTBOUND = "OUTBOUND";
    private static final String TYPE_COUNT = "COUNT";

    /** 流水类型（与 Task 58 约定一致，正数入库、负数出库） */
    private static final String TX_PDA_INBOUND = "PDA_INBOUND";

    private static final String TX_PDA_OUTBOUND = "PDA_OUTBOUND";
    private static final String TX_PDA_COUNT = "PDA_COUNT";

    private static final DateTimeFormatter NUM_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final TransactionService transactionService;
    private final InventoryService inventoryService;
    private final WarehouseService warehouseService;
    private final MtrInfoViewMapper mtrInfoViewMapper;
    private final QtyCheckHeaderMapper qtyCheckHeaderMapper;
    private final QtyCheckLineMapper qtyCheckLineMapper;
    private final com.easywing.platform.scm.inventory.mapper.InventoryLookupMapper lookupMapper;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public PdaServiceImpl(
            TransactionService transactionService,
            InventoryService inventoryService,
            WarehouseService warehouseService,
            MtrInfoViewMapper mtrInfoViewMapper,
            QtyCheckHeaderMapper qtyCheckHeaderMapper,
            QtyCheckLineMapper qtyCheckLineMapper,
            com.easywing.platform.scm.inventory.mapper.InventoryLookupMapper lookupMapper,
            com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.transactionService = transactionService;
        this.inventoryService = inventoryService;
        this.warehouseService = warehouseService;
        this.mtrInfoViewMapper = mtrInfoViewMapper;
        this.qtyCheckHeaderMapper = qtyCheckHeaderMapper;
        this.qtyCheckLineMapper = qtyCheckLineMapper;
        this.lookupMapper = lookupMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public Map<String, Object> tasks(String warehouseId, Integer limit) {
        Map<String, Object> out = new LinkedHashMap<>();
        List<Warehouse> locations =
                StringUtils.hasText(warehouseId) ? warehouseService.listLocations(warehouseId) : List.of();
        List<String> locationIds = locations.stream().map(Warehouse::getId).toList();

        List<Inventory> stocks;
        if (!locationIds.isEmpty()) {
            stocks = inventoryService
                    .lambdaQuery()
                    .in(Inventory::getWarehouseLocationId, locationIds)
                    .gt(Inventory::getQuantity, 0d)
                    .orderByDesc(Inventory::getModifyDate)
                    .last("LIMIT " + normalizeLimit(limit))
                    .list();
        } else {
            stocks = inventoryService
                    .lambdaQuery()
                    .gt(Inventory::getQuantity, 0d)
                    .orderByDesc(Inventory::getModifyDate)
                    .last("LIMIT " + normalizeLimit(limit))
                    .list();
        }

        // 按物料聚合库存（跨批次/库位求和），生成待作业任务
        Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();
        for (Inventory s : stocks) {
            Map<String, Object> task = grouped.computeIfAbsent(s.getMtrCodeId(), k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("mtrCodeId", k);
                m.put("qty", 0d);
                m.put("lotNumbers", new ArrayList<String>());
                m.put("warehouseLocationIds", new ArrayList<String>());
                m.put("status", "待作业");
                return m;
            });
            task.put("qty", (Double) task.get("qty") + nz(s.getQuantity()));
            appendIfAbsent(task, "lotNumbers", s.getLotNumber());
            appendIfAbsent(task, "warehouseLocationIds", s.getWarehouseLocationId());
        }
        List<Map<String, Object>> taskList = new ArrayList<>(grouped.values());

        // 今日已提交流水（已提交任务）
        LocalDateTime dayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        List<Map<String, Object>> submitted = transactionService
                .lambdaQuery()
                .ge(Transaction::getCreateDate, dayStart)
                .likeRight(Transaction::getTransactionType, "PDA_")
                .orderByDesc(Transaction::getCreateDate)
                .last("LIMIT " + normalizeLimit(limit))
                .list()
                .stream()
                .map(t -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("transactionId", t.getId());
                    m.put("type", t.getTransactionType());
                    m.put("mtrCodeId", t.getMtrCodeId());
                    m.put("qty", t.getTransactionQty());
                    m.put("lotNumber", t.getAtt4());
                    m.put("submitTime", t.getCreateDate());
                    m.put("status", "已提交");
                    return m;
                })
                .toList();

        out.put("warehouseId", warehouseId);
        out.put("pending", taskList);
        out.put("submitted", submitted);
        out.put("summary", Map.of("pendingCount", taskList.size(), "submittedCount", submitted.size()));
        return out;
    }

    @Override
    public Map<String, Object> scan(String code, String warehouseId, String colorId, String sizeId) {
        if (!StringUtils.hasText(code)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "扫码内容不能为空");
        }
        String trimmed = code.trim();
        List<MtrInfoView> hits = mtrInfoViewMapper.selectList(new LambdaQueryWrapper<MtrInfoView>()
                .eq(MtrInfoView::getMtrCodeId, trimmed)
                .or()
                .eq(MtrInfoView::getMtrCode, trimmed)
                .last("LIMIT 5"));
        if (hits.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未识别的条码: " + trimmed);
        }

        MtrInfoView mtr = pickMatched(hits, colorId);
        if (colorId != null && !colorId.isBlank() && !colorId.equals(mtr.getColorId())) {
            throw new BizException(
                    ErrorCode.BUSINESS_RULE_VIOLATION, "物料颜色不匹配：扫码物料颜色为 " + mtr.getColorName() + "，作业指定 " + colorId);
        }
        if (Boolean.FALSE.equals(mtr.getMtrIsEnabled())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "物料已停用: " + mtr.getMtrCode());
        }

        // 仓库（库位）匹配校验：指定仓库时，条码必须在该仓库/库位有库存
        Map<String, Object> stock = null;
        if (StringUtils.hasText(warehouseId)) {
            requireWarehouse(warehouseId);
            List<String> locationIds = warehouseService.listLocations(warehouseId).stream()
                    .map(Warehouse::getId)
                    .toList();
            if (!locationIds.isEmpty()) {
                List<Inventory> inv = inventoryService
                        .lambdaQuery()
                        .eq(Inventory::getMtrCodeId, mtr.getMtrCodeId())
                        .in(Inventory::getWarehouseLocationId, locationIds)
                        .list();
                if (inv.isEmpty()) {
                    throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "物料与仓库不匹配：该仓库无此物料库存");
                }
                stock = toStock(inv);
            }
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("matched", true);
        out.put("mtrCodeId", mtr.getMtrCodeId());
        out.put("mtrCode", mtr.getMtrCode());
        out.put("mtrName", mtr.getMtrName());
        out.put("mtrStandard", mtr.getMtrStandard());
        out.put("mtrUnit", mtr.getMtrUnit());
        out.put("colorId", mtr.getColorId());
        out.put("colorName", mtr.getColorName());
        out.put("colorCode", mtr.getColorCode());
        out.put("vdMtrId", mtr.getVdMtrId());
        out.put("sizeId", sizeId);
        out.put("warehouseId", warehouseId);
        out.put("stock", stock);
        return out;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitOnce(
            String requestId,
            String type,
            String mtrCodeId,
            Double qty,
            String warehouseLocationId,
            String lotNumber,
            String orderNum,
            String user) {
        if (!StringUtils.hasText(requestId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "requestId 必填（用于断网重传去重）");
        }
        // 先查幂等日志：同一请求号已处理过则原样返回，绝不重复加减库存
        List<Map<String, Object>> existing = lookupMapper.selectPdaSubmitLog(requestId);
        if (!existing.isEmpty()) {
            Map<String, Object> first = existing.get(0);
            Object json = first.containsKey("ResultJson") ? first.get("ResultJson") : first.get("resultjson");
            Map<String, Object> replay = new LinkedHashMap<>();
            if (json != null && StringUtils.hasText(String.valueOf(json))) {
                try {
                    replay = objectMapper.readValue(
                            String.valueOf(json),
                            new com.fasterxml.jackson.core.type.TypeReference<LinkedHashMap<String, Object>>() {});
                } catch (Exception ignored) {
                    // 日志内容损坏时退回最小响应，仍保证不重复落库
                }
            }
            replay.put("duplicated", true);
            replay.put("requestId", requestId);
            return replay;
        }

        Map<String, Object> result = submit(type, mtrCodeId, qty, warehouseLocationId, lotNumber, orderNum, user);

        String resultJson;
        try {
            resultJson = objectMapper.writeValueAsString(result);
        } catch (Exception ex) {
            resultJson = "{}";
        }
        lookupMapper.insertPdaSubmitLog(
                requestId, type, mtrCodeId, qty, warehouseLocationId, lotNumber, orderNum, user, resultJson, user);
        result.put("duplicated", false);
        result.put("requestId", requestId);
        return result;
    }

    @Override
    public Map<String, Object> submitBatch(List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "批量提交内容不能为空");
        }
        List<Map<String, Object>> results = new ArrayList<>();
        int success = 0;
        int failed = 0;
        int duplicated = 0;
        for (Map<String, Object> it : items) {
            String requestId = str(it, "requestId");
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("requestId", requestId);
            try {
                Map<String, Object> r = submitOnce(
                        requestId,
                        str(it, "type"),
                        str(it, "mtrCodeId"),
                        dbl(it, "qty"),
                        str(it, "warehouseLocationId"),
                        str(it, "lotNumber"),
                        str(it, "orderNum"),
                        str(it, "user"));
                row.put("success", true);
                row.put("duplicated", Boolean.TRUE.equals(r.get("duplicated")));
                row.put("data", r);
                success++;
                if (Boolean.TRUE.equals(r.get("duplicated"))) {
                    duplicated++;
                }
            } catch (Exception ex) {
                row.put("success", false);
                row.put("message", ex.getMessage());
                failed++;
            }
            results.add(row);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", items.size());
        out.put("success", success);
        out.put("failed", failed);
        out.put("duplicated", duplicated);
        out.put("items", results);
        return out;
    }

    private static String str(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : String.valueOf(v);
    }

    private static Double dbl(Map<String, Object> m, String k) {
        Object v = m.get(k);
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        if (v == null || !StringUtils.hasText(String.valueOf(v))) {
            return null;
        }
        try {
            return Double.valueOf(String.valueOf(v));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submit(
            String type,
            String mtrCodeId,
            Double qty,
            String warehouseLocationId,
            String lotNumber,
            String orderNum,
            String user) {
        String txType = normalizeType(type);
        if (!StringUtils.hasText(mtrCodeId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (qty == null || qty <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "作业数量必须大于0");
        }
        if (TYPE_OUTBOUND.equals(txType) && !StringUtils.hasText(warehouseLocationId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "出库作业必须指定库位");
        }
        if (TYPE_INBOUND.equals(txType) || TYPE_OUTBOUND.equals(txType)) {
            requireMtrEnabled(mtrCodeId);
        }
        if (StringUtils.hasText(warehouseLocationId)) {
            requireWarehouseLocation(warehouseLocationId);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("type", txType);
        out.put("mtrCodeId", mtrCodeId);
        out.put("qty", qty);
        out.put("lotNumber", lotNumber);

        if (TYPE_INBOUND.equals(txType)) {
            Inventory inv = upsertInventory(mtrCodeId, warehouseLocationId, lotNumber, qty);
            out.put("inventoryId", inv.getId());
            out.put("afterQty", inv.getQuantity());
        } else if (TYPE_OUTBOUND.equals(txType)) {
            Inventory inv = deductInventory(mtrCodeId, warehouseLocationId, lotNumber, qty);
            out.put("inventoryId", inv.getId());
            out.put("afterQty", inv.getQuantity());
        } else {
            // 盘点：写盘点单与实盘明细，不改库存
            QtyCheckHeader header = new QtyCheckHeader();
            header.setOrderNum(
                    StringUtils.hasText(orderNum)
                            ? orderNum
                            : "PDA" + LocalDateTime.now().format(NUM_FMT));
            header.setCategory(TYPE_COUNT);
            header.setAtt4("PDA_CHK");
            qtyCheckHeaderMapper.insert(header);

            QtyCheckLine line = new QtyCheckLine();
            line.setHeadId(header.getHeadId());
            line.setInQty(qty);
            line.setRemark("PDA 盘点 " + mtrCodeId);
            line.setAtt4(mtrCodeId);
            line.setAtt5(warehouseLocationId);
            line.setAtt6(lotNumber);
            qtyCheckLineMapper.insert(line);
            out.put("checkHeadId", header.getHeadId());
            out.put("checkLineId", line.getLineId());
        }

        Transaction tx = new Transaction();
        // 流水类型统一加 PDA_ 前缀，便于任务列表按来源过滤
        tx.setTransactionType(pdaTxType(txType));
        tx.setMtrCodeId(mtrCodeId);
        // 出库记负数流水
        tx.setTransactionQty(TYPE_OUTBOUND.equals(txType) ? -qty : qty);
        tx.setSourceHeadId(StringUtils.hasText(orderNum) ? orderNum : warehouseLocationId);
        tx.setSourceLineId(warehouseLocationId);
        // Att1~Att3 为数值列（批次/库位为文本，存 Att4~Att6）
        tx.setAtt3(qty);
        tx.setAtt4(StringUtils.hasText(lotNumber) ? lotNumber : "PDA");
        tx.setAtt5(warehouseLocationId);
        tx.setAtt6(user);
        transactionService.save(tx);
        out.put("transactionId", tx.getId());
        out.put("status", "已提交");
        return out;
    }

    // ------------------------------------------------------------------ helpers

    /** 作业类型 → 流水类型 */
    private String pdaTxType(String txType) {
        return switch (txType) {
            case TYPE_INBOUND -> TX_PDA_INBOUND;
            case TYPE_OUTBOUND -> TX_PDA_OUTBOUND;
            default -> TX_PDA_COUNT;
        };
    }

    private String normalizeType(String type) {
        if (!StringUtils.hasText(type)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "作业类型(Type)必填：INBOUND/OUTBOUND/COUNT");
        }
        String t = type.trim().toUpperCase();
        if (!TYPE_INBOUND.equals(t) && !TYPE_OUTBOUND.equals(t) && !TYPE_COUNT.equals(t)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "不支持的作业类型: " + type);
        }
        return TYPE_COUNT.equals(t) ? TYPE_COUNT : t;
    }

    private MtrInfoView pickMatched(List<MtrInfoView> hits, String colorId) {
        if (StringUtils.hasText(colorId)) {
            for (MtrInfoView h : hits) {
                if (colorId.equals(h.getColorId())) {
                    return h;
                }
            }
            // 有颜色要求但候选不匹配：返回首个便于报错信息提示颜色
            return hits.get(0);
        }
        return hits.get(0);
    }

    private void requireMtrEnabled(String mtrCodeId) {
        MtrInfoView mtr = mtrInfoViewMapper.selectOne(new LambdaQueryWrapper<MtrInfoView>()
                .eq(MtrInfoView::getMtrCodeId, mtrCodeId)
                .last("LIMIT 1"));
        if (mtr == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物料不存在: " + mtrCodeId);
        }
        if (Boolean.FALSE.equals(mtr.getMtrIsEnabled())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "物料已停用: " + mtrCodeId);
        }
    }

    private Warehouse requireWarehouse(String warehouseId) {
        Warehouse w = warehouseService.getById(warehouseId);
        if (w == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "仓库不存在: " + warehouseId);
        }
        if (Boolean.FALSE.equals(w.getIsEnabled())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仓库已停用: " + warehouseId);
        }
        return w;
    }

    private Warehouse requireWarehouseLocation(String locationId) {
        Warehouse loc = warehouseService.getById(locationId);
        if (loc == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库位不存在: " + locationId);
        }
        if (Boolean.FALSE.equals(loc.getIsEnabled())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "库位已停用: " + locationId);
        }
        return loc;
    }

    /** 入库：同物料+库位+批次库存合并累加（重复扫码自动累加） */
    private Inventory upsertInventory(String mtrCodeId, String locationId, String lotNumber, double qty) {
        Inventory exist = inventoryService
                .lambdaQuery()
                .eq(Inventory::getMtrCodeId, mtrCodeId)
                .eq(StringUtils.hasText(locationId), Inventory::getWarehouseLocationId, locationId)
                .eq(StringUtils.hasText(lotNumber), Inventory::getLotNumber, lotNumber)
                .last("LIMIT 1")
                .one();
        if (exist == null) {
            Inventory inv = new Inventory();
            inv.setMtrCodeId(mtrCodeId);
            inv.setWarehouseLocationId(locationId);
            inv.setLotNumber(lotNumber);
            inv.setQuantity(qty);
            inventoryService.save(inv);
            return inv;
        }
        double after = nz(exist.getQuantity()) + qty;
        inventoryService
                .lambdaUpdate()
                .eq(Inventory::getId, exist.getId())
                .set(Inventory::getQuantity, after)
                .update();
        exist.setQuantity(after);
        return exist;
    }

    /** 出库：校验可用数量（在库−冻结），扣减并回写 */
    private Inventory deductInventory(String mtrCodeId, String locationId, String lotNumber, double qty) {
        Inventory exist = inventoryService
                .lambdaQuery()
                .eq(Inventory::getMtrCodeId, mtrCodeId)
                .eq(Inventory::getWarehouseLocationId, locationId)
                .eq(StringUtils.hasText(lotNumber), Inventory::getLotNumber, lotNumber)
                .last("LIMIT 1")
                .one();
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "该库位无此物料库存: " + mtrCodeId + " / " + locationId);
        }
        double available = InventoryService.available(exist);
        if (qty > available) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "出库数量超过可用库存 " + available);
        }
        double after = nz(exist.getQuantity()) - qty;
        inventoryService
                .lambdaUpdate()
                .eq(Inventory::getId, exist.getId())
                .set(Inventory::getQuantity, after)
                .update();
        exist.setQuantity(after);
        return exist;
    }

    private Map<String, Object> toStock(List<Inventory> inv) {
        Map<String, Object> m = new LinkedHashMap<>();
        double total = 0, frozen = 0;
        for (Inventory i : inv) {
            total += nz(i.getQuantity());
            frozen += i.getAtt1() == null ? 0 : i.getAtt1();
        }
        m.put("totalQty", total);
        m.put("frozenQty", frozen);
        m.put("availableQty", total - frozen);
        return m;
    }

    private void appendIfAbsent(Map<String, Object> task, String key, String value) {
        if (!StringUtils.hasText(value)) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) task.get(key);
        if (!list.contains(value)) {
            list.add(value);
        }
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 100;
        }
        return Math.min(limit, 500);
    }

    private double nz(Double v) {
        return v == null ? 0d : v;
    }
}
