package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.mapper.TransactionMapper;
import com.easywing.platform.scm.inventory.mapper.WarehouseMapper;
import com.easywing.platform.scm.inventory.service.ReportService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 库存报表 端到端测试（Task 67）
 * <p>
 * 真实 MySQL 验证收发存勾稽（期初 + 入库 − 出库 = 期末）、流水明细、多维度统计、
 * 期间校验与 CSV 导出。夹具以 {@code rp-} 前缀创建并清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class InventoryReportE2ETest {

    private static final String P = "rp-";

    @Autowired
    private ReportService reportService;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private TransactionMapper transactionMapper;

    private String warehouseId;
    private String locationId;
    private String mtrA;
    private String mtrB;
    private LocalDate start;
    private LocalDate end;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        mtrA = uid();
        mtrB = uid();
        warehouseId = uid();
        locationId = uid();

        Warehouse wh = new Warehouse();
        wh.setId(warehouseId);
        wh.setWarehouseCode(P + "WH");
        wh.setWarehouseName("报表测试仓库");
        wh.setIsEnabled(true);
        warehouseMapper.insert(wh);

        Warehouse loc = new Warehouse();
        loc.setId(locationId);
        loc.setWarehouseCode(P + "LOC");
        loc.setWarehouseName("报表测试库位");
        loc.setParentId(warehouseId);
        loc.setIsEnabled(true);
        warehouseMapper.insert(loc);

        LocalDateTime now = LocalDateTime.now();
        start = now.toLocalDate().minusDays(3);
        end = now.toLocalDate();

        // 期间前：期初 100（物料 A）
        tx(mtrA, "IN", 100d, now.minusDays(10));
        // 期间内：入库 50、出库 30（物料 A）→ 期末 120
        tx(mtrA, "IN", 50d, now.minusDays(2));
        tx(mtrA, "OUT", -30d, now.minusDays(1));
        // 物料 B：期间内入库 20 → 期末 20，期初 0
        tx(mtrB, "IN", 20d, now.minusDays(1));

        // 现存库存与流水一致：A=120, B=20
        inv(mtrA, 120d);
        inv(mtrB, 20d);
    }

    @AfterEach
    void clean() {
        warehouseMapper.delete(new LambdaQueryWrapper<Warehouse>().likeRight(Warehouse::getId, P));
        inventoryMapper.delete(new LambdaQueryWrapper<Inventory>().likeRight(Inventory::getMtrCodeId, P));
        transactionMapper.delete(new LambdaQueryWrapper<Transaction>().likeRight(Transaction::getMtrCodeId, P));
    }

    private void tx(String mtr, String type, double qty, LocalDateTime at) {
        Transaction t = new Transaction();
        t.setTransactionType(type);
        t.setMtrCodeId(mtr);
        t.setTransactionQty(qty);
        t.setSourceLineId(locationId);
        t.setAtt4("LOT");
        t.setCreateDate(at);
        transactionMapper.insert(t);
    }

    private void inv(String mtr, double qty) {
        Inventory i = new Inventory();
        i.setMtrCodeId(mtr);
        i.setWarehouseLocationId(locationId);
        i.setLotNumber("LOT");
        i.setQuantity(qty);
        inventoryMapper.insert(i);
    }

    @Test
    @DisplayName("收发存汇总：期初 + 入库 − 出库 = 期末，且与现存库存一致")
    void summaryBalances() {
        Map<String, Object> r = reportService.summary(start, end, null, null, "mtr");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        Map<String, Object> rowA = find(records, mtrA);
        Map<String, Object> rowB = find(records, mtrB);

        assertEquals(100d, rowA.get("beginQty"), "A 期初应为期间前的 100");
        assertEquals(50d, rowA.get("inQty"));
        assertEquals(30d, rowA.get("outQty"));
        assertEquals(120d, rowA.get("endQty"), "A 期末应与现存库存一致");
        assertEquals(true, rowA.get("balanced"));

        assertEquals(0d, rowB.get("beginQty"), "B 期初为 0");
        assertEquals(20d, rowB.get("inQty"));
        assertEquals(20d, rowB.get("endQty"));

        // 每个维度行都满足勾稽等式
        for (Map<String, Object> row : records) {
            double begin = ((Number) row.get("beginQty")).doubleValue();
            double in = ((Number) row.get("inQty")).doubleValue();
            double out = ((Number) row.get("outQty")).doubleValue();
            double endQ = ((Number) row.get("endQty")).doubleValue();
            assertEquals(begin + in - out, endQ, 1e-6, "勾稽失败: " + row.get("key"));
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> totals = (Map<String, Object>) r.get("totals");
        assertEquals(100d, totals.get("beginQty"));
        assertEquals(70d, totals.get("inQty"));
        assertEquals(140d, totals.get("endQty"));
    }

    @Test
    @DisplayName("按天/月汇总：期间净变动与流水一致")
    void timeBuckets() {
        Map<String, Object> byDay = reportService.summary(start, end, null, null, "day");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> days = (List<Map<String, Object>>) byDay.get("records");
        double in = days.stream()
                .mapToDouble(d -> ((Number) d.get("inQty")).doubleValue())
                .sum();
        double out = days.stream()
                .mapToDouble(d -> ((Number) d.get("outQty")).doubleValue())
                .sum();
        assertEquals(70d, in, "按天入库合计应等于期间入库");
        assertEquals(30d, out);
        // 滚动勾稽：末行期末 = 总净变动
        Map<String, Object> last = days.get(days.size() - 1);
        assertEquals(40d, last.get("endQty"), "滚动期末应为净变动 40");

        Map<String, Object> byMonth = reportService.summary(start, end, null, null, "month");
        assertNotNull(byMonth.get("records"));
    }

    @Test
    @DisplayName("按仓库维度汇总与多维度接口一致")
    void warehouseDimension() {
        Map<String, Object> r = reportService.summary(start, end, warehouseId, null, "warehouse");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertFalse(records.isEmpty());
        assertEquals(warehouseId, records.get(0).get("key"));

        List<Map<String, Object>> dim = reportService.dimension(start, end, "warehouse", warehouseId);
        assertEquals(records.size(), dim.size());
    }

    @Test
    @DisplayName("流水明细：期间过滤、方向标注与分页")
    void detailFilters() {
        Map<String, Object> r = reportService.detail(start, end, null, mtrA, 1, 10);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) r.get("records");
        assertEquals(2, records.size(), "A 在期间内仅 2 条（50 入 / 30 出），期初流水不计入");
        assertEquals(2, r.get("total"));
        assertTrue(records.stream().anyMatch(x -> "入".equals(x.get("direction"))));
        assertTrue(records.stream().anyMatch(x -> "出".equals(x.get("direction"))));

        // 分页
        Map<String, Object> page2 = reportService.detail(start, end, null, mtrA, 2, 1);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> p2 = (List<Map<String, Object>>) page2.get("records");
        assertEquals(1, p2.size());
    }

    @Test
    @DisplayName("期间校验必填与顺序，非法维度拒绝")
    void validations() {
        assertThrows(BizException.class, () -> reportService.summary(null, end, null, null, "mtr"));
        assertThrows(BizException.class, () -> reportService.summary(end, start, null, null, "mtr"));
        assertThrows(BizException.class, () -> reportService.dimension(start, end, "color", null));
    }

    @Test
    @DisplayName("CSV 导出：含 BOM 与表头，汇总/明细均可用")
    void csvExport() {
        String summary = reportService.exportCsv("summary", start, end, null, null, "mtr");
        assertTrue(summary.startsWith("﻿"), "应带 UTF-8 BOM");
        assertTrue(summary.contains("维度,期初,入库,出库,期末"));
        assertTrue(summary.contains(mtrA));

        String detail = reportService.exportCsv("detail", start, end, null, mtrA, "mtr");
        assertTrue(detail.contains("流水ID,类型,物料编码ID"));
        assertTrue(detail.contains(mtrA));
    }

    private Map<String, Object> find(List<Map<String, Object>> rows, String key) {
        return rows.stream()
                .filter(r -> key.equals(r.get("key")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("未找到维度行: " + key));
    }
}
