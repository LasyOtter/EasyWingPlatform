package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.MtrInfoView;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.mapper.InventoryTestFixtureMapper;
import com.easywing.platform.scm.inventory.mapper.MtrInfoViewMapper;
import com.easywing.platform.scm.inventory.service.InventoryService;
import com.easywing.platform.scm.inventory.service.PdaService;
import com.easywing.platform.scm.inventory.service.TransactionService;
import com.easywing.platform.scm.inventory.service.WarehouseService;
import java.util.HashMap;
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
 * PDA 离线重传幂等 端到端测试
 * <p>
 * 核心风险：PDA 断网排队后重传，若服务端不幂等，会重复加减库存。
 * 本测试验证同一 {@code requestId} 只落库一次，重复提交原样返回首次结果。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class PdaOfflineResendE2ETest {

    private static final String P = "pr-";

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
    private InventoryTestFixtureMapper fixture;

    private String warehouseId;
    private String locationId;
    private String mtrCodeId;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    void setUp() {
        clean();
        warehouseId = uid();
        locationId = uid();
        mtrCodeId = uid();

        Warehouse wh = new Warehouse();
        wh.setId(warehouseId);
        wh.setWarehouseCode("PDA-RS-WH");
        wh.setWarehouseName("重传测试仓库");
        wh.setIsEnabled(true);
        warehouseService.save(wh);

        Warehouse loc = new Warehouse();
        loc.setId(locationId);
        loc.setWarehouseCode("PDA-RS-LOC");
        loc.setWarehouseName("重传测试库位");
        loc.setParentId(warehouseId);
        loc.setIsEnabled(true);
        warehouseService.save(loc);

        MtrInfoView view = new MtrInfoView();
        view.setMtrCodeId(mtrCodeId);
        view.setMtrId(uid());
        view.setMtrCode("PDA-RS-MTR");
        view.setMtrName("重传测试物料");
        view.setMtrUnit("米");
        view.setColorId(P + "c");
        view.setColorName("白色");
        view.setMtrVdId(uid());
        view.setVdMtrId(uid());
        view.setMtrIsEnabled(true);
        view.setMtrCodeIsEnabled(true);
        mtrInfoViewMapper.insert(view);
    }

    @AfterEach
    void clean() {
        warehouseService.lambdaUpdate().likeRight(Warehouse::getId, P).remove();
        inventoryService.lambdaUpdate().likeRight(Inventory::getMtrCodeId, P).remove();
        transactionService
                .lambdaUpdate()
                .likeRight(Transaction::getMtrCodeId, P)
                .remove();
        mtrInfoViewMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MtrInfoView>()
                .likeRight(MtrInfoView::getMtrCodeId, P));
        fixture.deletePdaSubmitLogsByPrefix(P);
    }

    private double stockOf(String location) {
        return inventoryService
                .lambdaQuery()
                .eq(Inventory::getMtrCodeId, mtrCodeId)
                .eq(Inventory::getWarehouseLocationId, location)
                .list()
                .stream()
                .mapToDouble(i -> i.getQuantity() == null ? 0d : i.getQuantity())
                .sum();
    }

    @Test
    @DisplayName("入库重传 3 次：库存只加一次，后两次标记 duplicated")
    void inboundResendOnlyOnce() {
        String reqId = uid();

        Map<String, Object> first =
                pdaService.submitOnce(reqId, "INBOUND", mtrCodeId, 10d, locationId, "LOT1", null, "pda-user");
        assertEquals(false, first.get("duplicated"), "首次提交不应标记重复");

        Map<String, Object> second =
                pdaService.submitOnce(reqId, "INBOUND", mtrCodeId, 10d, locationId, "LOT1", null, "pda-user");
        Map<String, Object> third =
                pdaService.submitOnce(reqId, "INBOUND", mtrCodeId, 10d, locationId, "LOT1", null, "pda-user");
        assertEquals(true, second.get("duplicated"), "第二次应识别为重复");
        assertEquals(true, third.get("duplicated"), "第三次应识别为重复");

        assertEquals(10d, stockOf(locationId), 0.001, "库存只应增加一次 10");
        Long txCount = transactionService
                .lambdaQuery()
                .likeRight(Transaction::getMtrCodeId, P)
                .count();
        assertEquals(1L, txCount, "只应产生一条流水");
    }

    @Test
    @DisplayName("出库重传 2 次：库存只扣一次，避免超扣")
    void outboundResendOnlyOnce() {
        // 先入库 20
        pdaService.submitOnce(uid(), "INBOUND", mtrCodeId, 20d, locationId, "LOT2", null, "u");
        assertEquals(20d, stockOf(locationId), 0.001);

        String outReq = uid();
        pdaService.submitOnce(outReq, "OUTBOUND", mtrCodeId, 5d, locationId, "LOT2", null, "u");
        Map<String, Object> dup =
                pdaService.submitOnce(outReq, "OUTBOUND", mtrCodeId, 5d, locationId, "LOT2", null, "u");

        assertEquals(true, dup.get("duplicated"));
        assertEquals(15d, stockOf(locationId), 0.001, "库存只应扣一次 5，剩余 15");
    }

    @Test
    @DisplayName("不同 requestId 视为两次作业，正常累加")
    void differentRequestIdAccumulates() {
        pdaService.submitOnce(uid(), "INBOUND", mtrCodeId, 3d, locationId, "LOTA", null, "u");
        pdaService.submitOnce(uid(), "INBOUND", mtrCodeId, 4d, locationId, "LOTA", null, "u");
        assertEquals(7d, stockOf(locationId), 0.001);
    }

    @Test
    @DisplayName("requestId 缺失 → 拒绝")
    void requestIdRequired() {
        BizException ex = assertThrows(
                BizException.class,
                () -> pdaService.submitOnce(null, "INBOUND", mtrCodeId, 1d, locationId, null, null, "u"));
        assertTrue(ex.getMessage().contains("requestId"), ex.getMessage());
    }

    @Test
    @DisplayName("批量重传：已提交的标记 duplicated，新项正常入库，单条失败不影响其余")
    void submitBatchMixed() {
        String doneReq = uid();
        pdaService.submitOnce(doneReq, "INBOUND", mtrCodeId, 2d, locationId, "LOTB", null, "u");

        Map<String, Object> a = new HashMap<>();
        a.put("requestId", doneReq);
        a.put("type", "INBOUND");
        a.put("mtrCodeId", mtrCodeId);
        a.put("qty", 2);
        a.put("warehouseLocationId", locationId);
        a.put("lotNumber", "LOTB");

        Map<String, Object> b = new HashMap<>();
        b.put("requestId", uid());
        b.put("type", "INBOUND");
        b.put("mtrCodeId", mtrCodeId);
        b.put("qty", 6);
        b.put("warehouseLocationId", locationId);
        b.put("lotNumber", "LOTC");

        Map<String, Object> bad = new HashMap<>();
        bad.put("requestId", uid());
        bad.put("type", "OUTBOUND");
        bad.put("mtrCodeId", mtrCodeId);
        bad.put("qty", -1); // 非法数量
        bad.put("warehouseLocationId", locationId);

        Map<String, Object> r = pdaService.submitBatch(List.of(a, b, bad));
        assertEquals(3, ((Number) r.get("total")).intValue());
        assertEquals(2, ((Number) r.get("success")).intValue(), "前两条应成功");
        assertEquals(1, ((Number) r.get("failed")).intValue(), "非法数量那条应失败");
        assertEquals(1, ((Number) r.get("duplicated")).intValue(), "已提交那条应标记重复");

        // 库存 = 2（首次） + 6（新项） = 8，重复那条不再加
        assertEquals(8d, stockOf(locationId), 0.001);
        assertNotNull(r.get("items"));
    }
}
