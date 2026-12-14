package com.easywing.platform.scm.purchase;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.purchase.controller.ApplyMaterielHeaderController;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielHeader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 物料申购单打印数据 端到端测试（原 {@code Print_ApplyMateriel}）。
 * <p>验证物料、供应商物料、采购单号、可售库存和预计金额（采购量 × 单价）真实回传。
 * 夹具统一使用 {@code pra-} 前缀（4 + 32 位 UUID = 36，匹配 char(36) 主键）。
 */
@SpringBootTest
class ApplyMaterielPrintDataE2ETest {

    private static final String P = "pra-";

    @Autowired
    private ApplyMaterielHeaderController controller;
    @Autowired
    private JdbcTemplate jdbc;

    private String headId;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM MTR_Inventory WHERE MtrCodeId LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_Warehouse WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ApplyMaterielLine WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ApplyMaterielHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_MaterielHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_VdMateriel WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_Vendor WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_MaterielCode WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM MTR_Materiel WHERE Id LIKE ?", P + "%");
    }

    private void seed() {
        headId = uid();
        String mtrId = uid();
        String codeId = uid();
        String vdId = uid();
        String vdMtrId = uid();
        String poHeadId = uid();
        String warehouseId = uid();
        String excludedWarehouseId = uid();

        jdbc.update("""
                INSERT INTO MTR_Materiel (Id, IsEnabled, MtrCode, MtrName, MtrUnit, MtrStandard, MtrWidth, CheckStatus, CreateBy, CreateDate)
                VALUES (?,?, 'MTR-PRINT-001', '打印测试面料', '米', '150D', 150, '免检', 'tester', NOW())
                """, mtrId, 1);
        jdbc.update("""
                INSERT INTO MTR_MaterielCode (Id, MtrId, ColorId, ItemName, IsEnabled, CreateBy, CreateDate, DefaultVdMtrId, ItemCode)
                VALUES (?,?,?,?,1,'tester',NOW(),?,'MC-PRINT-001')
                """, codeId, mtrId, uid(), "黑色", vdMtrId);
        jdbc.update("""
                INSERT INTO MTR_VdMateriel (Id, VdId, VdColorCode, MtrStandard, IsEnabled, CreateBy, CreateDate)
                VALUES (?,?, 'VD-BLK', '150D', 1, 'tester', NOW())
                """, vdMtrId, vdId);
        jdbc.update("""
                INSERT INTO VD_Vendor (Id, IsEnabled, VdName, VdShortName, VdCategory, CreateBy, CreateDate)
                VALUES (?,?, '打印测试供应商全称', '打印测试供应商', '面料', 'tester', NOW())
                """, vdId, 1);
        jdbc.update("""
                INSERT INTO PO_MaterielHeader (HeadId, OrderNum, VdId, CreateBy, CreateDate)
                VALUES (?, 'PO-PRINT-001', ?, 'tester', NOW())
                """, poHeadId, vdId);
        jdbc.update("""
                INSERT INTO PO_ApplyMaterielHeader (HeadId, OrderNum, OrderCatagory, DesignYear, DesignSeason, Designer, CreateBy, CreateDate)
                VALUES (?, 'REQ-PRINT-001', '面料申购', 2026, '春', '测试设计师', 'tester', NOW())
                """, headId);
        jdbc.update("""
                INSERT INTO PO_ApplyMaterielLine
                  (LineId, HeadId, PoMaterielId, MtrCodeId, OrderNum, DesignCode, IsUrgent, ReqQty, UnitPrice, PurchaseQty, ReqStorageDate, CreateBy, CreateDate)
                VALUES (?,?,?,?,'', 'D-PRINT-001', 1, 100, 12.5, 8, DATE_ADD(NOW(), INTERVAL 7 DAY), 'tester', NOW())
                """, uid(), headId, poHeadId, codeId);
        jdbc.update("""
                INSERT INTO MTR_Warehouse (Id, IsEnabled, WarehouseName, CreateBy, CreateDate)
                VALUES (?,1,'正常仓','tester',NOW())
                """, warehouseId);
        jdbc.update("""
                INSERT INTO MTR_Warehouse (Id, IsEnabled, WarehouseName, CreateBy, CreateDate)
                VALUES (?,1,'跨速隔离仓','tester',NOW())
                """, excludedWarehouseId);
        jdbc.update("""
                INSERT INTO MTR_Inventory (Id, WarehouseLocationId, MtrCodeId, Quantity, CreateBy, CreateDate)
                VALUES (?, ?, ?, 30, 'tester', NOW())
                """, uid(), warehouseId, codeId);
        jdbc.update("""
                INSERT INTO MTR_Inventory (Id, WarehouseLocationId, MtrCodeId, Quantity, CreateBy, CreateDate)
                VALUES (?, ?, ?, 999, 'tester', NOW())
                """, uid(), excludedWarehouseId, codeId);
    }

    private static Object valueIgnoreCase(Map<?, ?> map, String key) {
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (key.equals(String.valueOf(entry.getKey()))) {
                return entry.getValue();
            }
        }
        return null;
    }

    @Test
    @DisplayName("申购打印：物料、供应商、采购单号、可售库存和预计金额完整回传")
    void printDataReturnsJoinedRows() {
        seed();

        Map<String, Object> data = controller.printData(headId).getData();
        assertNotNull(data);
        ApplyMaterielHeader head = (ApplyMaterielHeader) data.get("head");
        assertEquals("REQ-PRINT-001", head.getOrderNum());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) data.get("lines");
        assertEquals(1, lines.size());
        Map<String, Object> line = lines.get(0);
        assertEquals("MTR-PRINT-001", valueIgnoreCase(line, "itemCode"));
        assertEquals("黑色", valueIgnoreCase(line, "colorName"));
        assertEquals("打印测试供应商", valueIgnoreCase(line, "vdShortName"));
        assertEquals("VD-BLK", valueIgnoreCase(line, "vdColorCode"));
        assertEquals("PO-PRINT-001", valueIgnoreCase(line, "poOrderNum"));
        assertEquals(30d, ((Number) valueIgnoreCase(line, "invQty")).doubleValue(), 0.001,
                "跨速仓库存应按原口径排除");
        assertEquals(100d, ((Number) valueIgnoreCase(line, "purchaseAmt")).doubleValue(), 0.001,
                "预计金额应为采购量 8 × 单价 12.5");
    }

    @Test
    @DisplayName("申购打印：申请不存在时报错")
    void printDataNotFound() {
        BizException ex = assertThrows(BizException.class, () -> controller.printData(uid()));
        assertTrue(ex.getMessage().contains("采购申请不存在"), ex.getMessage());
    }
}
