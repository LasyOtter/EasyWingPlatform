package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.MtrInfoView;
import com.easywing.platform.scm.inventory.entity.QtyCheckLine;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.mapper.MtrInfoViewMapper;
import com.easywing.platform.scm.inventory.mapper.QtyCheckLineMapper;
import com.easywing.platform.scm.inventory.service.InventoryService;
import com.easywing.platform.scm.inventory.service.PdaService;
import com.easywing.platform.scm.inventory.service.QtyCheckHeaderService;
import com.easywing.platform.scm.inventory.service.TransactionService;
import com.easywing.platform.scm.inventory.service.WarehouseService;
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
 * PDA 移动作业 端到端测试（Task 70）
 * <p>
 * 以真实 MySQL（scm 库）验证三条链路：
 * scan 条码识别与颜色/仓库匹配校验、submit 入库合并累加与出库扣减、COUNT 盘点落盘点单；
 * 夹具（物料视图行/仓库/库位/库存/流水）全部以 {@code pda-e2e} 前缀创建并在前后清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class PdaWorkflowE2ETest {

    /** 夹具前缀（主键列为 CHAR(36)，前缀+UUID 不能超过 36 字符） */
    private static final String P = "pe-";

    @Autowired
    private PdaService pdaService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private MtrInfoViewMapper mtrInfoViewMapper;

    @Autowired
    private QtyCheckHeaderService qtyCheckHeaderService;

    @Autowired
    private QtyCheckLineMapper qtyCheckLineMapper;

    private String warehouseId;
    private String locationId;
    private String mtrCodeId;
    private String mtrCode;

    /** 生成长度合规的夹具主键（前缀 3 + UUID 去横线 32 = 35） */
    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        warehouseId = uid();
        locationId = uid();
        mtrCodeId = uid();
        mtrCode = "PDA-E2E-MTR-001";

        Warehouse wh = new Warehouse();
        wh.setId(warehouseId);
        wh.setWarehouseCode("PDA-E2E-WH");
        wh.setWarehouseName("PDA 测试仓库");
        wh.setIsEnabled(true);
        warehouseService.save(wh);

        Warehouse loc = new Warehouse();
        loc.setId(locationId);
        loc.setWarehouseCode("PDA-E2E-LOC");
        loc.setWarehouseName("PDA 测试库位");
        loc.setParentId(warehouseId);
        loc.setIsEnabled(true);
        warehouseService.save(loc);

        // 物料视图为只读视图表，直接写行模拟 MTR_MaterielCode 联表结果
        MtrInfoView view = new MtrInfoView();
        view.setMtrCodeId(mtrCodeId);
        view.setMtrId(uid());
        view.setMtrCode(mtrCode);
        view.setMtrName("PDA 测试物料");
        view.setMtrUnit("米");
        view.setMtrStandard("150D");
        view.setColorId(P + "color");
        view.setColorName("黑色");
        view.setMtrVdId(uid());
        view.setVdMtrId(uid());
        view.setMtrIsEnabled(true);
        view.setMtrCodeIsEnabled(true);
        mtrInfoViewMapper.insert(view);
    }

    @AfterEach
    void clean() {
        warehouseService.lambdaUpdate().likeRight(Warehouse::getId, P).remove();
        inventoryService.lambdaUpdate().likeRight(Inventory::getId, P).remove();
        inventoryService.lambdaUpdate().likeRight(Inventory::getMtrCodeId, P).remove();
        transactionService
                .lambdaUpdate()
                .likeRight(Transaction::getMtrCodeId, P)
                .remove();
        mtrInfoViewMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MtrInfoView>()
                .likeRight(MtrInfoView::getMtrCodeId, P));
        List<String> heads = qtyCheckHeaderService
                .lambdaQuery()
                .likeRight(com.easywing.platform.scm.inventory.entity.QtyCheckHeader::getOrderNum, "PDA")
                .list()
                .stream()
                .map(com.easywing.platform.scm.inventory.entity.QtyCheckHeader::getHeadId)
                .toList();
        if (!heads.isEmpty()) {
            qtyCheckLineMapper.delete(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QtyCheckLine>()
                            .in(QtyCheckLine::getHeadId, heads));
            qtyCheckHeaderService
                    .lambdaUpdate()
                    .in(com.easywing.platform.scm.inventory.entity.QtyCheckHeader::getHeadId, heads)
                    .remove();
        }
    }

    @Test
    @DisplayName("扫码：按物料编码识别、带出物料与颜色；颜色不匹配即时报错")
    void scanMatchesMaterial() {
        Map<String, Object> r = pdaService.scan(mtrCode, null, null, null);
        assertEquals(true, r.get("matched"));
        assertEquals(mtrCodeId, r.get("mtrCodeId"));
        assertEquals("PDA 测试物料", r.get("mtrName"));
        assertEquals("黑色", r.get("colorName"));

        // 颜色不匹配 → 拒绝
        BizException colorErr =
                assertThrows(BizException.class, () -> pdaService.scan(mtrCode, null, "other-color", null));
        assertTrue(colorErr.getMessage().contains("颜色不匹配"));

        // 未识别条码
        BizException notFound =
                assertThrows(BizException.class, () -> pdaService.scan("PDA-E2E-NOT-EXIST", null, null, null));
        assertTrue(notFound.getMessage().contains("未识别"));
    }

    @Test
    @DisplayName("入库：同物料同库位同批次重复提交自动累加，并写流水")
    void inboundAccumulates() {
        Map<String, Object> first = pdaService.submit("INBOUND", mtrCodeId, 10d, locationId, "LOT-A", null, "tester");
        assertEquals(10d, first.get("afterQty"));

        Map<String, Object> second = pdaService.submit("INBOUND", mtrCodeId, 5d, locationId, "LOT-A", null, "tester");
        assertEquals(15d, second.get("afterQty"), "重复扫码应累加库存");

        List<Inventory> inv = inventoryService
                .lambdaQuery()
                .eq(Inventory::getMtrCodeId, mtrCodeId)
                .eq(Inventory::getWarehouseLocationId, locationId)
                .eq(Inventory::getLotNumber, "LOT-A")
                .list();
        assertEquals(1, inv.size(), "同批次应合并为一条库存");
        assertEquals(15d, inv.get(0).getQuantity());

        List<Transaction> tx = transactionService
                .lambdaQuery()
                .eq(Transaction::getMtrCodeId, mtrCodeId)
                .eq(Transaction::getTransactionType, "PDA_INBOUND")
                .list();
        assertEquals(2, tx.size(), "每次提交都应留流水");
    }

    @Test
    @DisplayName("出库：扣减库存，超可用量拒绝；无库存库位拒绝")
    void outboundDeducts() {
        pdaService.submit("INBOUND", mtrCodeId, 10d, locationId, "LOT-B", null, "tester");

        Map<String, Object> out = pdaService.submit("OUTBOUND", mtrCodeId, 4d, locationId, "LOT-B", null, "tester");
        assertEquals(6d, out.get("afterQty"));

        BizException over = assertThrows(
                BizException.class,
                () -> pdaService.submit("OUTBOUND", mtrCodeId, 99d, locationId, "LOT-B", null, "tester"));
        assertTrue(over.getMessage().contains("超过可用库存"));

        BizException noStock = assertThrows(
                BizException.class,
                () -> pdaService.submit("OUTBOUND", mtrCodeId, 1d, P + "no-such-loc", "LOT-B", null, "tester"));
        assertTrue(
                noStock.getMessage().contains("库位不存在") || noStock.getMessage().contains("无此物料库存"));
    }

    @Test
    @DisplayName("出库：未指定库位被拒绝；冻结库存不可出")
    void outboundGuards() {
        BizException noLoc = assertThrows(
                BizException.class, () -> pdaService.submit("OUTBOUND", mtrCodeId, 1d, null, null, null, "tester"));
        assertTrue(noLoc.getMessage().contains("必须指定库位"));

        Map<String, Object> in = pdaService.submit("INBOUND", mtrCodeId, 10d, locationId, "LOT-C", null, "tester");
        String invId = (String) in.get("inventoryId");
        inventoryService.freeze(invId, 8d, "质检冻结");

        // 可用 = 10 - 8 = 2，出 5 应拒绝
        BizException frozen = assertThrows(
                BizException.class,
                () -> pdaService.submit("OUTBOUND", mtrCodeId, 5d, locationId, "LOT-C", null, "tester"));
        assertTrue(frozen.getMessage().contains("超过可用库存"));
    }

    @Test
    @DisplayName("盘点：写盘点单与实盘明细，不改库存")
    void countWritesCheckSheet() {
        Map<String, Object> r = pdaService.submit("COUNT", mtrCodeId, 88d, locationId, "LOT-D", "PDA-CHK-1", "tester");
        String headId = (String) r.get("checkHeadId");
        assertNotNull(headId);

        assertNotNull(qtyCheckHeaderService.getById(headId));
        QtyCheckLine line = qtyCheckLineMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QtyCheckLine>()
                        .eq(QtyCheckLine::getHeadId, headId)
                        .last("LIMIT 1"));
        assertNotNull(line);
        assertEquals(88d, line.getInQty());
        assertEquals(mtrCodeId, line.getAtt4());

        // 盘点不改库存
        assertEquals(
                0,
                inventoryService
                        .lambdaQuery()
                        .eq(Inventory::getMtrCodeId, mtrCodeId)
                        .list()
                        .size());
    }

    @Test
    @DisplayName("任务列表：按仓库聚合在库物料为待作业，并回显今日已提交")
    void tasksAggregates() {
        pdaService.submit("INBOUND", mtrCodeId, 7d, locationId, "LOT-E", null, "tester");

        Map<String, Object> r = pdaService.tasks(warehouseId, 50);
        assertNotNull(r.get("pending"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> pending = (List<Map<String, Object>>) r.get("pending");
        assertTrue(pending.stream().anyMatch(t -> mtrCodeId.equals(t.get("mtrCodeId"))), "待作业任务应包含该物料");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> submitted = (List<Map<String, Object>>) r.get("submitted");
        assertTrue(submitted.stream().anyMatch(t -> mtrCodeId.equals(t.get("mtrCodeId"))), "已提交流水应包含该物料");
    }

    @Test
    @DisplayName("非法作业类型与非法数量被拒绝")
    void invalidInput() {
        assertThrows(
                BizException.class, () -> pdaService.submit("MOVE", mtrCodeId, 1d, locationId, null, null, "tester"));
        assertThrows(
                BizException.class,
                () -> pdaService.submit("INBOUND", mtrCodeId, 0d, locationId, null, null, "tester"));
        assertThrows(
                BizException.class, () -> pdaService.submit("INBOUND", null, 1d, locationId, null, null, "tester"));
    }
}
