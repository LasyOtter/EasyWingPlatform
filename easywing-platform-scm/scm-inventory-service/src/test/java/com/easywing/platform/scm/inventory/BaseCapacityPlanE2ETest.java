package com.easywing.platform.scm.inventory;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.inventory.entity.BaseCapacityPlan;
import com.easywing.platform.scm.inventory.service.BaseCapacityPlanService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 产能规划 业务规则端到端测试（原 WARN/BaseCapacityPlanController）
 */
@SpringBootTest
class BaseCapacityPlanE2ETest {

    private static final String P = "bcp-";

    @Autowired
    private BaseCapacityPlanService service;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM WARN_BaseCapacityPlan WHERE VdId LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_Vendor WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_StyleType WHERE Id LIKE ?", P + "%");
    }

    private String vendor(String shortName) {
        String id = uid();
        jdbc.update("INSERT INTO VD_Vendor (Id, VdShortName, IsEnabled) VALUES (?, ?, 1)", id, shortName);
        return id;
    }

    private String style(String name) {
        String id = uid();
        jdbc.update("INSERT INTO BASE_StyleType (Id, Name, IsEnabled) VALUES (?, ?, 1)", id, name);
        return id;
    }

    private BaseCapacityPlan row(String vdId, String season, String styleType, double allotPer) {
        BaseCapacityPlan e = new BaseCapacityPlan();
        e.setVdId(vdId);
        e.setSeason(season);
        e.setStyleType(styleType);
        e.setMthCapacity(1000);
        e.setCapacityCoefficient(1.2);
        e.setAllotPer(allotPer);
        return e;
    }

    @Test
    @DisplayName("新增成功且 AuditStatus 默认 0")
    void saveOk() {
        String vd = vendor(P + "甲厂");
        String st = style(P + "连衣裙");
        BaseCapacityPlan e = row(vd, "春夏", st, 60);
        service.save(e);
        assertNotNull(service.getById(e.getId()));
        assertEquals(0, service.getById(e.getId()).getAuditStatus());
    }

    @Test
    @DisplayName("工厂不存在拒绝")
    void rejectMissingVendor() {
        String st = style(P + "半身裙");
        BizException ex = assertThrows(BizException.class,
                () -> service.save(row(uid(), "春夏", st, 10)));
        assertTrue(ex.getMessage().contains("不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("工厂+季节+品类重复拒绝")
    void rejectDuplicate() {
        String vd = vendor(P + "乙厂");
        String st = style(P + "衬衫");
        service.save(row(vd, "春夏", st, 40));
        BizException ex = assertThrows(BizException.class,
                () -> service.save(row(vd, "春夏", st, 10)));
        assertTrue(ex.getMessage().contains("已存在"), ex.getMessage());
    }

    @Test
    @DisplayName("同季节品类 AllotPer 合计超过100拒绝")
    void rejectAllotOver100() {
        String vd1 = vendor(P + "丙厂");
        String vd2 = vendor(P + "丁厂");
        String st = style(P + "大衣");
        service.save(row(vd1, "秋冬", st, 70));
        BizException ex = assertThrows(BizException.class,
                () -> service.save(row(vd2, "秋冬", st, 40)));
        assertTrue(ex.getMessage().contains("不能超过100"), ex.getMessage());
        assertTrue(ex.getMessage().contains("70"), ex.getMessage());
        assertTrue(ex.getMessage().contains("40"), ex.getMessage());
    }

    @Test
    @DisplayName("编辑排除自身计算占比")
    void updateExcludesSelf() {
        String vd = vendor(P + "戊厂");
        String st = style(P + "针织衫");
        BaseCapacityPlan e = row(vd, "春夏", st, 80);
        service.save(e);

        BaseCapacityPlan patch = row(vd, "春夏", st, 90);
        patch.setId(e.getId());
        service.updateById(patch);
        assertEquals(90.0, service.getById(e.getId()).getAllotPer());
    }

    @Test
    @DisplayName("删除审核状态拦截：通过/审核中不可删，退回可删")
    void deleteAuditGuard() {
        String vd = vendor(P + "己厂");
        String st = style(P + "卫衣");
        BaseCapacityPlan e = row(vd, "春夏", st, 30);
        service.save(e);

        jdbc.update("UPDATE WARN_BaseCapacityPlan SET AuditStatus = 1 WHERE Id = ?", e.getId());
        BizException ex1 = assertThrows(BizException.class, () -> service.removeById(e.getId()));
        assertTrue(ex1.getMessage().contains("当前审核状态不能删除"), ex1.getMessage());

        jdbc.update("UPDATE WARN_BaseCapacityPlan SET AuditStatus = 2 WHERE Id = ?", e.getId());
        service.removeById(e.getId());
        assertNull(service.getById(e.getId()));
    }

    @Test
    @DisplayName("负数产能拒绝")
    void rejectNegative() {
        String vd = vendor(P + "庚厂");
        String st = style(P + "棉服");
        BaseCapacityPlan e = row(vd, "秋冬", st, 10);
        e.setMthCapacity(-1);
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("不能为负"), ex.getMessage());
    }
}
