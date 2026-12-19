package com.easywing.platform.scm.design;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.entity.ProcessCost;
import com.easywing.platform.scm.design.mapper.DesignFixtureMapper;
import com.easywing.platform.scm.design.service.ProcessCostService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 三套成本（生产加工/二次加工/ODM） 端到端测试（移植自原 CST/ProcessCost1~3）
 * <ul>
 *   <li>费用代码自动生成：款号P01 / E01 / M01</li>
 *   <li>唯一性：生产加工 DsId+Category；二次/ODM DsId+ProcessCategory+ColorId</li>
 *   <li>大货BOM已提交(AuditStatus IN 1,3)不可新增；配置=1 时放行</li>
 *   <li>审核状态：仅 0待提交/2退回可编辑；3不可删、1不可删</li>
 *   <li>ODM：Price&gt;0、各档取 Price、IsContainTaxProfit=true</li>
 *   <li>批量按颜色新增</li>
 * </ul>
 */
@SpringBootTest
class ProcessCostE2ETest {

    private static final String P = "pc-";

    @Autowired
    private ProcessCostService service;

    @Autowired
    private DesignFixtureMapper fixture;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        fixture.deleteProcessCostByDsIdLike(P + "%");
        fixture.deleteItemBomHeaderBySkcDsIdLike(P + "%");
        fixture.deleteItemSkcByDsIdLike(P + "%");
        fixture.deleteDesignByIdLike(P + "%");
        fixture.deleteColorByIdLike(P + "%");
        fixture.deleteVendorByIdLike(P + "%");
        fixture.deleteProcessCostConfig();
    }

    private String design(String code) {
        String id = uid();
        fixture.insertDesign(id, code);
        return id;
    }

    private String color() {
        String id = uid();
        fixture.insertColor(id, "色" + id.substring(3, 7), "C" + id.substring(3, 7), 1);
        return id;
    }

    private String vendor() {
        String id = uid();
        fixture.insertVendor(id);
        return id;
    }

    private String itemBomSubmitted(String dsId, String colorId, int auditStatus) {
        String skcId = uid();
        fixture.insertItemSkc(skcId, "SKC" + skcId.substring(6, 12), dsId, colorId);
        String headId = uid();
        fixture.insertItemBomHeader(headId, skcId, auditStatus);
        return headId;
    }

    private ProcessCost base(String dsId, String category) {
        ProcessCost e = new ProcessCost();
        e.setDsId(dsId);
        e.setCategory(category);
        e.setProcessCategory("车缝");
        e.setUseNum(1.0);
        e.setPrice(10.0);
        e.setTaxPoint(0.0);
        return e;
    }

    // ==================== 生产加工 ====================

    @Test
    @DisplayName("生产加工：费用代码自动生成 P01，审核状态 0")
    void productionCodeGen() {
        String ds = design("PCP01001");
        ProcessCost e = base(ds, ProcessCostService.CAT_PRODUCTION);
        service.save(e);
        ProcessCost saved = service.getById(e.getId());
        assertEquals("PCP01001P01", saved.getOrderNum());
        assertEquals(0, saved.getAuditStatus());
    }

    @Test
    @DisplayName("生产加工：同款同类别重复 → 拒绝")
    void productionDuplicate() {
        String ds = design("PCP01002");
        service.save(base(ds, ProcessCostService.CAT_PRODUCTION));
        BizException ex =
                assertThrows(BizException.class, () -> service.save(base(ds, ProcessCostService.CAT_PRODUCTION)));
        assertTrue(ex.getMessage().contains("不能重复添加"), ex.getMessage());
    }

    @Test
    @DisplayName("生产加工：大货BOM已提交不可新增")
    void productionGuardSubmittedBom() {
        String ds = design("PCP01003");
        itemBomSubmitted(ds, color(), 3);
        BizException ex =
                assertThrows(BizException.class, () -> service.save(base(ds, ProcessCostService.CAT_PRODUCTION)));
        assertTrue(ex.getMessage().contains("大货BOM已提交"), ex.getMessage());
    }

    @Test
    @DisplayName("设计不存在 → 拒绝")
    void rejectUnknownDesign() {
        BizException ex =
                assertThrows(BizException.class, () -> service.save(base(uid(), ProcessCostService.CAT_PRODUCTION)));
        assertTrue(ex.getMessage().contains("找不到设计款号"), ex.getMessage());
    }

    @Test
    @DisplayName("未知类别 → 拒绝")
    void rejectUnknownCategory() {
        String ds = design("PCP01004");
        ProcessCost e = base(ds, "随便类别");
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("未知的成本类别"), ex.getMessage());
    }

    // ==================== 二次加工 ====================

    @Test
    @DisplayName("二次加工：费用代码 E01，颜色与加工厂必填且须存在")
    void secondaryBasics() {
        String ds = design("PCE01005");
        String c1 = color();
        ProcessCost e = base(ds, ProcessCostService.CAT_SECONDARY);
        e.setColorId(c1);
        e.setProcessVdId(vendor());
        service.save(e);
        assertEquals("PCE01005E01", service.getById(e.getId()).getOrderNum());

        ProcessCost noColor = base(ds, ProcessCostService.CAT_SECONDARY);
        noColor.setProcessCategory("手工");
        noColor.setProcessVdId(vendor());
        BizException ex1 = assertThrows(BizException.class, () -> service.save(noColor));
        assertTrue(ex1.getMessage().contains("颜色不能为空"), ex1.getMessage());

        ProcessCost badColor = base(ds, ProcessCostService.CAT_SECONDARY);
        badColor.setProcessCategory("手工");
        badColor.setColorId(uid());
        badColor.setProcessVdId(vendor());
        BizException ex2 = assertThrows(BizException.class, () -> service.save(badColor));
        assertTrue(ex2.getMessage().contains("找不到颜色"), ex2.getMessage());

        ProcessCost badVd = base(ds, ProcessCostService.CAT_SECONDARY);
        badVd.setColorId(color());
        badVd.setProcessVdId(uid());
        BizException ex3 = assertThrows(BizException.class, () -> service.save(badVd));
        assertTrue(ex3.getMessage().contains("找不到加工厂"), ex3.getMessage());
    }

    @Test
    @DisplayName("二次加工：同款+同色+同类别重复拒绝，不同颜色E02")
    void secondaryUniqueAndSequence() {
        String ds = design("PCE01006");
        String vd = vendor();
        String c1 = color();
        String c2 = color();
        ProcessCost a = base(ds, ProcessCostService.CAT_SECONDARY);
        a.setColorId(c1);
        a.setProcessVdId(vd);
        service.save(a);

        ProcessCost dup = base(ds, ProcessCostService.CAT_SECONDARY);
        dup.setColorId(c1);
        dup.setProcessVdId(vd);
        BizException ex = assertThrows(BizException.class, () -> service.save(dup));
        assertTrue(ex.getMessage().contains("不能重复添加"), ex.getMessage());

        ProcessCost b = base(ds, ProcessCostService.CAT_SECONDARY);
        b.setColorId(c2);
        b.setProcessVdId(vd);
        service.save(b);
        assertEquals("PCE01006E02", service.getById(b.getId()).getOrderNum());
    }

    @Test
    @DisplayName("二次加工：大货BOM已提交拦截，配置=1放行")
    void secondaryGuardAndConfigBypass() {
        String ds = design("PCE01007");
        String c1 = color();
        String vd = vendor();
        itemBomSubmitted(ds, c1, 1);

        ProcessCost e = base(ds, ProcessCostService.CAT_SECONDARY);
        e.setColorId(c1);
        e.setProcessVdId(vd);
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("大货BOM已提交"), ex.getMessage());

        fixture.insertProcessCostConfig();
        service.save(e);
        assertNotNull(e.getId());
    }

    @Test
    @DisplayName("数值校验：UseNum/价格/税点为负拒绝，文案与原系统一致")
    void negativeValues() {
        String ds = design("PCE01008");
        ProcessCost a = base(ds, ProcessCostService.CAT_SECONDARY);
        a.setColorId(color());
        a.setProcessVdId(vendor());
        a.setUseNum(-1.0);
        assertTrue(assertThrows(BizException.class, () -> service.save(a))
                .getMessage()
                .contains("单位用量不能小于0"));

        ProcessCost b = base(ds, ProcessCostService.CAT_SECONDARY);
        b.setProcessCategory("手工");
        b.setColorId(color());
        b.setProcessVdId(vendor());
        b.setTaxPoint(-1.0);
        assertTrue(assertThrows(BizException.class, () -> service.save(b))
                .getMessage()
                .contains("税点不能小于0"));
    }

    // ==================== ODM ====================

    @Test
    @DisplayName("ODM：费用代码M01，各档取Price、含税利强制true")
    void odmNormalize() {
        String ds = design("PCM01009");
        ProcessCost e = base(ds, ProcessCostService.CAT_ODM);
        e.setColorId(color());
        e.setProcessVdId(vendor());
        e.setPrice(25.0);
        service.save(e);
        ProcessCost saved = service.getById(e.getId());
        assertEquals("PCM01009M01", saved.getOrderNum());
        assertEquals(25.0, saved.getPriceLevel1());
        assertEquals(25.0, saved.getPriceLevel5());
        assertEquals(Boolean.TRUE, saved.getIsContainTaxProfit());
    }

    @Test
    @DisplayName("ODM：Price<=0拒绝")
    void odmPriceMustPositive() {
        String ds = design("PCM01010");
        ProcessCost e = base(ds, ProcessCostService.CAT_ODM);
        e.setColorId(color());
        e.setProcessVdId(vendor());
        e.setPrice(0.0);
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("单价不能小于0"), ex.getMessage());
    }

    @Test
    @DisplayName("批量按颜色新增：2颜色生成2行E01/E02，中途失败整批回滚")
    void batchByColors() {
        String ds = design("PCE01011");
        String vd = vendor();
        ProcessCost tpl = base(ds, ProcessCostService.CAT_SECONDARY);
        tpl.setProcessVdId(vd);
        String c1 = color();
        String c2 = color();
        int created = service.saveBatchByColors(tpl, List.of(c1, c2));
        assertEquals(2, created);
        assertEquals(2L, service.lambdaQuery().eq(ProcessCost::getDsId, ds).count());

        // 第二个颜色不存在 → 整批回滚
        String ds2 = design("PCE01012");
        ProcessCost tpl2 = base(ds2, ProcessCostService.CAT_SECONDARY);
        tpl2.setProcessVdId(vd);
        assertThrows(BizException.class, () -> service.saveBatchByColors(tpl2, List.of(color(), uid())));
        assertEquals(0L, service.lambdaQuery().eq(ProcessCost::getDsId, ds2).count(), "失败应整批回滚");
    }

    // ==================== 编辑/删除审核状态 ====================

    @Test
    @DisplayName("编辑：审核中/已通过不可编辑，待提交/退回可编辑")
    void editAuditGuard() {
        String ds = design("PCP01013");
        ProcessCost e = base(ds, ProcessCostService.CAT_PRODUCTION);
        service.save(e);

        for (int st : new int[] {1, 3, 4}) {
            fixture.updateProcessCostAuditStatus(e.getId(), st);
            ProcessCost patch = base(ds, ProcessCostService.CAT_PRODUCTION);
            patch.setId(e.getId());
            BizException ex = assertThrows(BizException.class, () -> service.updateById(patch));
            assertTrue(ex.getMessage().contains("当前审核状态不能编辑"), ex.getMessage());
        }
        fixture.updateProcessCostAuditStatus(e.getId(), 2);
        ProcessCost ok = base(ds, ProcessCostService.CAT_PRODUCTION);
        ok.setId(e.getId());
        service.updateById(ok);
    }

    @Test
    @DisplayName("删除：已通过/审核中不可删，待提交可删")
    void deleteAuditGuard() {
        String ds = design("PCP01014");
        ProcessCost e = base(ds, ProcessCostService.CAT_PRODUCTION);
        service.save(e);

        fixture.updateProcessCostAuditStatus(e.getId(), 3);
        assertTrue(assertThrows(BizException.class, () -> service.removeById(e.getId()))
                .getMessage()
                .contains("审核通过，无法删除"));

        fixture.updateProcessCostAuditStatus(e.getId(), 1);
        assertTrue(assertThrows(BizException.class, () -> service.removeById(e.getId()))
                .getMessage()
                .contains("正在审核，无法删除"));

        fixture.updateProcessCostAuditStatus(e.getId(), 0);
        service.removeById(e.getId());
        assertEquals(null, service.getById(e.getId()));
    }

    @Test
    @DisplayName("费用代码不可经编辑变更")
    void orderNumImmutable() {
        String ds = design("PCP01015");
        ProcessCost e = base(ds, ProcessCostService.CAT_PRODUCTION);
        service.save(e);
        String orig = e.getOrderNum();

        ProcessCost patch = base(ds, ProcessCostService.CAT_PRODUCTION);
        patch.setId(e.getId());
        patch.setOrderNum("HACK0001");
        service.updateById(patch);
        assertEquals(orig, service.getById(e.getId()).getOrderNum());
    }
}
