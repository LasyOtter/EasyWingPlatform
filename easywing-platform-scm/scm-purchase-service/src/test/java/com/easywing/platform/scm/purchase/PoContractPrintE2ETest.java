package com.easywing.platform.scm.purchase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.purchase.controller.ProductHeaderController;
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
 * 采购合同（撞款）打印数据 端到端测试（移植原 {@code Print_PoContract_ZK}）。
 * <p>覆盖：甲乙方回填、按款号反查制单、单价 = 成本 × 倍数、合计、默认倍数 1、无供应商时拒绝。
 */
@SpringBootTest
class PoContractPrintE2ETest {

    private static final String P = "pct-";

    @Autowired
    private ProductHeaderController controller;

    @Autowired
    private PurchaseTestFixtureMapper fixture;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        fixture.deleteOrderAllotByOrderPrefix(P + "%");
        fixture.deleteCostAccountHeaderByBillPrefix(P + "%");
        fixture.deleteProductLineByLinePrefix(P + "%");
        fixture.deleteProductHeaderByHeadPrefix(P + "%");
        fixture.deleteItemSkcByIdPrefix(P + "%");
        fixture.deleteColorByIdPrefix(P + "%");
        fixture.deleteVendorByIdPrefix(P + "%");
        fixture.deletePriceTimesConfig(P + "%");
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
        fixture.insertProductHeader(headId, orderNum);
        String skcId = uid();
        fixture.insertItemSkc(skcId, skcCode, colorId);
        fixture.insertProductLine(uid(), headId, skcId, qtyM, qtyL, qtyM + qtyL);
        if (newCost != null) {
            fixture.insertCostAccountHeader(uid(), orderNum, skcCode, newCost);
        }
        String vdId = uid();
        fixture.insertVendorForContract(vdId, P + "乙方名称", P + "乙方财务名", P + "乙方简称", P + "乙方地址");
        fixture.insertOrderAllot(uid(), orderNum, vdId);
        return orderNum;
    }

    @Test
    @DisplayName("按制单号打印：甲乙方回填、单价=成本×倍数、合计一致")
    void contractByOrderNum() {
        fixture.insertPriceTimesConfig(P + "测试倍数");
        String color = uid();
        fixture.insertColor(color, P + "黑色", P + "BK");
        String orderNum = buildOrder(P + "SPU001", color, 10.0, 30, 20);

        var data = controller.contractPrintData(orderNum, null).getData();
        assertEquals(orderNum, v(data, "orderNum"));
        assertEquals("广州市云格电子商务有限公司", v((Map<String, Object>) v(data, "partyA"), "printName"));
        assertEquals(P + "乙方财务名", v((Map<String, Object>) v(data, "partyB"), "_vdName"), "乙方名称应优先 FncVdName");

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
        fixture.insertColor(color, P + "白色", P + "WH");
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
        fixture.insertColor(color, P + "红色", P + "RD");
        String orderNum = P + "NO-VENDOR";
        String headId = uid();
        fixture.insertProductHeaderNoCategory(headId, orderNum);
        fixture.insertProductLineNoSkc(uid(), headId);

        BizException ex = assertThrows(BizException.class, () -> controller.contractPrintData(orderNum, null));
        assertTrue(ex.getMessage().contains("供应商"));
    }
}
