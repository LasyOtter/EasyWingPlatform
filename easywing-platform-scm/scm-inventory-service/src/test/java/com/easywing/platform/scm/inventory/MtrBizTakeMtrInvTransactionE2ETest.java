package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.inventory.controller.TakeMtrBizController;
import com.easywing.platform.scm.inventory.mapper.InventoryTestFixtureMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 物料领料单（新）+ 出库单（新）+ 库存异动报表 端到端测试。
 * <p>移植原 {@code MTR/TakeMtr2}、{@code MTR/TakeMtrOut2}、{@code MTR/InvTransaction} 核心口径。
 */
@SpringBootTest
class MtrBizTakeMtrInvTransactionE2ETest {

    private static final String P = "mb-";

    @Autowired
    private TakeMtrBizController controller;

    @Autowired
    private InventoryTestFixtureMapper fixture;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        // 主键为自动 UUID，不能按 Id 前缀清理：按测试写入的业务字段前缀精确定位（兼容历史 mb-/mtrb- 两种前缀）
        fixture.deleteMtrBizOutLines();
        fixture.deleteMtrBizOutHeaders();
        fixture.deleteMtrBizLines();
        fixture.deleteMtrBizHeaders();
        // 单号计数表同步归零，避免测试与历史残留撞号
        fixture.deleteRecentOrderNums();
        fixture.deleteTransactionsByPrefix(P);
        fixture.deleteInventoryByPrefix(P);
        fixture.deleteMaterielCodesByPrefix(P);
        fixture.deleteColorsByPrefix(P);
        fixture.deleteWarehousesByPrefix(P);
        fixture.deleteQtyCheckHeadersByPrefix(P);
        fixture.deleteRecentOrderNums();
    }

    private PageQuery page() {
        PageQuery q = new PageQuery();
        q.setPage(1);
        q.setSize(20);
        return q;
    }

    private Object v(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private String header() {
        String headId = uid();
        fixture.insertTakeMtrHeader(headId, P + "领料单", P + "领料人");
        return headId;
    }

    @Test
    @DisplayName("领料单：单号自动生成；明细状态决定出库状态（空/待出库/已出库）")
    void takeMtrRules() {
        var created = controller
                .createTakeMtr(new TakeMtrBizController.TakeMtrRequest(
                        null, P + "生产领用", P + "制单", P + "SPU01", P + "张三", P + "常规领料", P + "备注"))
                .getData();
        assertTrue(created.getOrderNum().startsWith("H"), "领料单号应为 H 前缀");
        String headId = created.getHeadId();

        var before = controller.takeMtrs(page(), created.getOrderNum(), null).getData();
        assertEquals(1, before.getTotal());
        assertNull(v(before.getRecords().get(0), "lineStatus"), "无明细时出库状态为空");

        fixture.insertTakeMtrLinePending(uid(), headId);
        var pending = controller.takeMtrs(page(), created.getOrderNum(), null).getData();
        assertEquals("待出库", v(pending.getRecords().get(0), "lineStatus"));
        assertEquals(1, ((Number) v(pending.getRecords().get(0), "lineCount")).intValue());

        fixture.markTakeMtrLineOut(headId);
        var done = controller.takeMtrs(page(), created.getOrderNum(), null).getData();
        assertEquals("已出库", v(done.getRecords().get(0), "lineStatus"));
    }

    @Test
    @DisplayName("出库单：领料单必须存在，单号 K 前缀，列表回填领料单号与物料编码串")
    void takeMtrOutRules() {
        assertThrows(BizException.class, () -> controller.createTakeMtrOut(Map.of("takeMtrId", uid())));

        String takeHead = header();
        var out = controller
                .createTakeMtrOut(Map.of("takeMtrId", takeHead, "remark", P + "出库"))
                .getData();
        assertTrue(out.getOrderNum().startsWith("K"), "出库单号应为 K 前缀");
        assertEquals(takeHead, out.getTakeMtrId());

        String mtrCode = uid();
        fixture.insertMaterielCode(mtrCode, P + "M001", P + "面料");
        fixture.insertTakeMtrOutLine(uid(), out.getHeadId(), mtrCode);

        var list = controller.takeMtrOuts(page(), out.getOrderNum()).getData();
        assertEquals(1, list.getTotal());
        Map<String, Object> row = list.getRecords().get(0);
        assertTrue(String.valueOf(v(row, "itemCode")).contains(P + "M001"));
        assertEquals(P + "领料单", v(row, "mtrOrderNum"));
    }

    @Test
    @DisplayName("库存异动报表：类型中文映射、来源单号按类型回填、按类型筛选")
    void invTransactionRules() {
        String color = uid();
        fixture.insertColor(color, P + "蓝", P + "B01");
        String mtrCode = uid();
        fixture.insertMaterielCodeWithColor(mtrCode, P + "M002", P + "里布", color);
        String wh = uid();
        fixture.insertWarehouse(wh, P + "主仓");
        String inv = uid();
        fixture.insertInventory(inv, wh, mtrCode);

        String checkHead = uid();
        fixture.insertQtyCheckHeader(checkHead, P + "盘点单", P + "盘盈");
        String trId = uid();
        fixture.insertTransaction(trId, "4", mtrCode, 8, checkHead);

        var data = controller.invTransactions(page(), P + "M002", null).getData();
        assertEquals(1, data.getTotal());
        Map<String, Object> row = data.getRecords().get(0);
        assertEquals("盘盈入库", v(row, "transactionTypeName"));
        assertEquals(P + "盘点单", v(row, "sourceOrderNum"), "盘盈应回填盘点单号");
        assertEquals(P + "M002", v(row, "itemCode"));
        assertEquals(P + "主仓", v(row, "warehouseName"));

        assertEquals(
                0, controller.invTransactions(page(), P + "M002", "2").getData().getTotal());
        assertEquals(
                1, controller.invTransactions(page(), P + "M002", "4").getData().getTotal());
    }
}
