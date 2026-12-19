package com.easywing.platform.scm.base;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.base.controller.ColorController;
import com.easywing.platform.scm.base.entity.OPMYearSeasonPlanInc;
import com.easywing.platform.scm.base.mapper.BaseTestDataMapper;
import com.easywing.platform.scm.base.service.OPMYearSeasonPlanIncService;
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
 * 采购域两项配置功能 端到端测试
 * <ul>
 *   <li>采购计划增量申请（原 {@code PLN/ItemPoLimitYearSeasonPlanInc}）：
 *       年月必填、归一到月初、不得早于上月、主计划必须存在</li>
 *   <li>颜色分类（原 {@code PO/ColorCategory}）：
 *       只列启用颜色、空分类显示「空」、首次填写记录创建时间</li>
 * </ul>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class PoLimitIncAndColorCategoryE2ETest {

    private static final String P = "pl-";

    @Autowired
    private OPMYearSeasonPlanIncService incService;

    @Autowired
    private ColorController colorController;

    @Autowired
    private BaseTestDataMapper testData;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        testData.deletePlanIncByPrefix(P);
        testData.deletePlanByPrefix(P);
        testData.deleteColorByPrefix(P);
    }

    /** 造一条品牌月度主计划 */
    private void mainPlan(String brand, LocalDateTime mth) {
        testData.insertMainPlan(brand, mth);
    }

    private OPMYearSeasonPlanInc inc(String brand, LocalDateTime mth) {
        OPMYearSeasonPlanInc e = new OPMYearSeasonPlanInc();
        e.setBrandName(brand);
        e.setPlanMth(mth);
        e.setSpringInc(100);
        return e;
    }

    // ==================== 采购计划增量申请 ====================

    @Test
    @DisplayName("正常新增：年月归一到当月初")
    void normalizePlanMth() {
        String brand = P + "品牌A";
        LocalDateTime mth = LocalDateTime.now().withDayOfMonth(15).withHour(10);
        mainPlan(brand, mth.toLocalDate().withDayOfMonth(1).atStartOfDay());

        OPMYearSeasonPlanInc e = inc(brand, mth);
        incService.save(e);

        OPMYearSeasonPlanInc saved = incService.getById(e.getId());
        assertNotNull(saved);
        assertEquals(1, saved.getPlanMth().getDayOfMonth(), "年月应归一到当月 1 日");
    }

    @Test
    @DisplayName("年月为空 → 拒绝")
    void rejectNullPlanMth() {
        BizException ex = assertThrows(BizException.class, () -> incService.save(inc(P + "品牌B", null)));
        assertTrue(ex.getMessage().contains("年月不能为空"), ex.getMessage());
    }

    @Test
    @DisplayName("年月早于上个月 → 拒绝")
    void rejectTooOldPlanMth() {
        String brand = P + "品牌C";
        LocalDateTime tooOld = LocalDate.now().minusMonths(3).withDayOfMonth(1).atStartOfDay();
        mainPlan(brand, tooOld);

        BizException ex = assertThrows(BizException.class, () -> incService.save(inc(brand, tooOld)));
        assertTrue(ex.getMessage().contains("年月不能小于上个月"), ex.getMessage());
    }

    @Test
    @DisplayName("上个月本身允许")
    void allowLastMonth() {
        String brand = P + "品牌D";
        LocalDateTime lastMonth =
                LocalDate.now().minusMonths(1).withDayOfMonth(1).atStartOfDay();
        mainPlan(brand, lastMonth);

        OPMYearSeasonPlanInc e = inc(brand, lastMonth);
        incService.save(e);
        assertNotNull(e.getId());
    }

    @Test
    @DisplayName("主计划不存在 → 找不到计划数据")
    void rejectNoMainPlan() {
        BizException ex =
                assertThrows(BizException.class, () -> incService.save(inc(P + "无计划品牌", LocalDateTime.now())));
        assertTrue(ex.getMessage().contains("找不到计划数据"), ex.getMessage());
    }

    @Test
    @DisplayName("未填品牌 → 拒绝")
    void rejectMissingBrand() {
        BizException ex = assertThrows(BizException.class, () -> incService.save(inc(null, LocalDateTime.now())));
        assertTrue(ex.getMessage().contains("品牌"), ex.getMessage());
    }

    // ==================== 颜色分类 ====================

    @Test
    @DisplayName("颜色分类只列启用颜色")
    void poCategoriesOnlyEnabled() {
        String c1 = P + "C1";
        String c2 = P + "C2";
        testData.insertColor(uid(), "红", c1, true);
        testData.insertColor(uid(), "蓝", c2, false);

        List<Map<String, Object>> rows = colorController.poCategories(P).getData();
        assertEquals(1, rows.size(), "停用颜色不应出现");
    }

    @Test
    @DisplayName("空采购分类显示为「空」")
    void emptyCategoryShowsKong() {
        String code = P + "C3";
        testData.insertColorWithCategory(uid(), "绿", code, null);

        List<Map<String, Object>> rows = colorController.poCategories(code).getData();
        assertEquals(1, rows.size());
        assertEquals("空", rows.get(0).get("isPoColorCategory"), "空分类应显示为「空」");
    }

    @Test
    @DisplayName("非空采购分类原样显示")
    void nonEmptyCategoryAsIs() {
        String code = P + "C4";
        testData.insertColorWithCategory(uid(), "黄", code, "基础色");

        List<Map<String, Object>> rows = colorController.poCategories(code).getData();
        assertEquals("基础色", rows.get(0).get("isPoColorCategory"));
    }

    @Test
    @DisplayName("更新颜色分类：记录创建时间")
    void updatePoCategoryRecordsCreate() {
        String id = uid();
        testData.insertColor(id, "紫", P + "C5", true);

        colorController.updatePoCategory(id, new ColorController.PoCategoryRequest("潮流色", "首批填写"));

        Map<String, Object> row = testData.selectColorCategory(id);
        assertEquals("潮流色", row.get("PoColorCategory"));
        assertEquals("首批填写", row.get("PoRemark"));
        assertNotNull(row.get("PoCreateDate"), "首次填写应记录创建时间");
    }

    @Test
    @DisplayName("更新颜色分类：颜色不存在 → 拒绝")
    void updateUnknownColor() {
        BizException ex = assertThrows(
                BizException.class,
                () -> colorController.updatePoCategory(uid(), new ColorController.PoCategoryRequest("x", "y")));
        assertTrue(ex.getMessage().contains("找不到数据"), ex.getMessage());
    }
}
