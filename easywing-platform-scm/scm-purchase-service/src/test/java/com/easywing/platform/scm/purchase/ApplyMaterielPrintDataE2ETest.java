package com.easywing.platform.scm.purchase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.purchase.controller.ApplyMaterielHeaderController;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielHeader;
import com.easywing.platform.scm.purchase.mapper.PurchaseTestFixtureMapper;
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
    private PurchaseTestFixtureMapper fixture;

    private String headId;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        fixture.deleteMtrInventoryByCodePrefix(P + "%");
        fixture.deleteMtrWarehouseByIdPrefix(P + "%");
        fixture.deleteApplyMaterielLineByHeadPrefix(P + "%");
        fixture.deleteApplyMaterielHeaderByHeadPrefix(P + "%");
        fixture.deleteMaterielHeaderByHeadPrefix(P + "%");
        fixture.deleteVdMaterielByIdPrefix(P + "%");
        fixture.deleteVendorByIdPrefix(P + "%");
        fixture.deleteMaterielCodeByIdPrefix(P + "%");
        fixture.deleteMaterielByIdPrefix(P + "%");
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

        fixture.insertMtrMateriel(mtrId);
        fixture.insertMtrMaterielCode(codeId, mtrId, uid(), vdMtrId);
        fixture.insertMtrVdMateriel(vdMtrId, vdId);
        fixture.insertVendorForApplyPrint(vdId);
        fixture.insertMaterielHeaderForApplyPrint(poHeadId, vdId);
        fixture.insertApplyMaterielHeaderForPrint(headId);
        fixture.insertApplyMaterielLineForPrint(uid(), headId, poHeadId, codeId);
        fixture.insertWarehouse(warehouseId, "正常仓");
        fixture.insertWarehouse(excludedWarehouseId, "跨速隔离仓");
        fixture.insertMtrInventory(uid(), warehouseId, codeId, 30);
        fixture.insertMtrInventory(uid(), excludedWarehouseId, codeId, 999);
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
        assertEquals(30d, ((Number) valueIgnoreCase(line, "invQty")).doubleValue(), 0.001, "跨速仓库存应按原口径排除");
        assertEquals(
                100d, ((Number) valueIgnoreCase(line, "purchaseAmt")).doubleValue(), 0.001, "预计金额应为采购量 8 × 单价 12.5");
    }

    @Test
    @DisplayName("申购打印：申请不存在时报错")
    void printDataNotFound() {
        BizException ex = assertThrows(BizException.class, () -> controller.printData(uid()));
        assertTrue(ex.getMessage().contains("采购申请不存在"), ex.getMessage());
    }
}
