package com.easywing.platform.scm.purchase;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.purchase.controller.ProductHeaderController;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 采购合同（撞款）打印数据 端到端测试（移植原 {@code Print_PoContract_ZK}）。
 * <p>覆盖：甲乙方回填、按款号反查制单、单价 = 成本 × 倍数、合计、默认倍数 1、无供应商时拒绝。
 */
@SpringBootTest
class PoContractPrintE2ETest {

    private static final String P = "pct-";

    @Autowired private ProductHeaderController controller;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM FNC_CostAccountHeader WHERE BillNo LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductLine WHERE LineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemSkc WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_Vendor WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_Config WHERE ParaCode = 'PO_PRODUCT_COM' AND Remark LIKE ?", P + "%");
    }

    private Object v(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private double num(Object o) {
        return o instanceof Number n ? n.doubleValue() : 0d;
    }

    /** 造一单：头(已审/生产中) + 行 + SKC + 颜色 + 成本 + 分配供应商，返回制单号 */
    private String buildOrder(String skcCode, String colorId, Double newCost, double qtyM, double qtyL) {
        String orderNum = P + UUID.randomUUID().toString().substring(0, 8);
        String headId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, OrderCategory, CreateDate)
                VALUES (?, ?, 1, 3, '首单', NOW())
                """, headId, orderNum);
        String skcId = uid();
        jdbc.update("""
                INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemSpu, ColorId, CreateDate)
                VALUES (?, ?, ?, ?, NOW())
                """, skcId, skcCode, skcCode, colorId);
        jdbc.update("""
                INSERT INTO PO_ProductLine (LineId, HeadId, ItemSkcId, PoStatus, Qty_M, Qty_L, Qty_Total, ReqStorageDate)
                VALUES (?, ?, ?, '正常', ?, ?, ?, NOW())
                """, uid(), headId, skcId, qtyM, qtyL, qtyM + qtyL);
        if (newCost != null) {
            jdbc.update("""
                    INSERT INTO FNC_CostAccountHeader (HeadId, BillNo, SkcCode, NewCost, IsContainTax, CreateDate)
                    VALUES (?, ?, ?, ?, 1, NOW())
                    """, uid(), orderNum, skcCode, newCost);
        }
        String vdId = uid();
        jdbc.update("""
                INSERT INTO VD_Vendor (Id, VdName, FncVdName, VdShortName, Addr, IsEnabled, CreateDate)
                VALUES (?, ?, ?, ?, ?, 1, NOW())
                """, vdId, P + "乙方名称", P + "乙方财务名", P + "乙方简称", P + "乙方地址");
        jdbc.update("""
                INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId, AuditStatus, VdConfirmDateFirst, CreateDate)
                VALUES (?, ?, ?, 3, NOW(), NOW())
                """, uid(), orderNum, vdId);
        return orderNum;
    }

    @Test
    @DisplayName("按制单号打印：甲乙方回填、单价=成本×倍数、合计一致")
    void contractByOrderNum() {
        jdbc.update("INSERT INTO SYS_Config (ParaCode, ParaValue2, Remark) VALUES ('PO_PRODUCT_COM', '1.5', ?)",
                P + "测试倍数");
        String color = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code) VALUES (?, ?, ?)", color, P + "黑色", P + "BK");
        String orderNum = buildOrder(P + "SPU001", color, 10.0, 30, 20);

        var data = controller.contractPrintData(orderNum, null).getData();
        assertEquals(orderNum, v(data, "orderNum"));
        assertEquals("广州市云格电子商务有限公司", v((Map<String, Object>) v(data, "partyA"), "printName"));
        assertEquals(P + "乙方财务名", v((Map<String, Object>) v(data, "partyB"), "_vdName"),
                "乙方名称应优先 FncVdName");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) v(data, "lines");
        assertEquals(1, lines.size());
        assertEquals(15.0, num(v(lines.get(0), "price")), 0.001, "单价 = 10 × 1.5");
        assertEquals(750.0, num(v(lines.get(0), "poAmt")), 0.001, "50 × 15");
        assertEquals("是", v(lines.get(0), "isContainTaxText"));

        Map<String, Object> summary = (Map<String, Object>) v(data, "summary");
        assertEquals(30.0, num(v(summary, "qtyM")), 0.001);
        assertEquals(50.0, num(v(summary, "qtyTotal")), 0.001);
        assertEquals(750.0, num(v(summary, "poAmtTotal")), 0.001);
    }

    @Test
    @DisplayName("按款号反查制单；无倍数配置时按 1 计算")
    void contractBySkcAndDefaultTimes() {
        String color = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code) VALUES (?, ?, ?)", color, P + "白色", P + "WH");
        String orderNum = buildOrder(P + "SPU002", color, 20.0, 1, 1);

        var data = controller.contractPrintData(null, P + "SPU002").getData();
        assertEquals(orderNum, v(data, "orderNum"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) v(data, "lines");
        assertEquals(20.0, num(v(lines.get(0), "price")), 0.001, "无倍数配置时按 1");
        assertEquals(40.0, num(v(lines.get(0), "poAmt")), 0.001);
    }

    @Test
    @DisplayName("无供应商分配时明确报「找不到供应商信息」；参数全空报缺参")
    void missingVendorAndParams() {
        assertThrows(BizException.class, () -> controller.contractPrintData(null, null));

        String color = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code) VALUES (?, ?, ?)", color, P + "红色", P + "RD");
        String orderNum = P + "NO-VENDOR";
        String headId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, CreateDate)
                VALUES (?, ?, 1, 3, NOW())
                """, headId, orderNum);
        jdbc.update("""
                INSERT INTO PO_ProductLine (LineId, HeadId, PoStatus, Qty_Total, ReqStorageDate)
                VALUES (?, ?, '正常', 5, NOW())
                """, uid(), headId);

        BizException ex = assertThrows(BizException.class, () -> controller.contractPrintData(orderNum, null));
        assertTrue(ex.getMessage().contains("供应商"));
    }
}
