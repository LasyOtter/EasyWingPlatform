package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.service.DesignService;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 设计档案必填/唯一/状态机/版本 端到端测试（对应设计档案本体页面）。
 * <p>夹具 {@code dsgx-} 前缀，清理按编号前缀与版本表关联删除。
 */
@SpringBootTest
class DesignArchiveRuleE2ETest {

    private static final String P = "dsgx-";

    @Autowired private DesignService service;
    @Autowired private JdbcTemplate jdbc;

    private static String code() {
        return P + UUID.randomUUID().toString().substring(0, 8);
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_DesignVersion WHERE DsId IN (SELECT Id FROM DS_Design WHERE DesignCode LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE DesignCode LIKE ?", P + "%");
    }

    private Design design(String code) {
        Design d = new Design();
        d.setDesignCode(code);
        d.setDesigner(P + "设计师");
        d.setStyleType1(P + "styletype");
        return d;
    }

    @Test
    @DisplayName("必填校验：编号/设计师/款式缺一不可，重复编号拒绝")
    void requiredAndUnique() {
        Design noCode = design(null);
        BizException e1 = assertThrows(BizException.class, () -> service.save(noCode));
        assertTrue(e1.getMessage().contains("设计编号"));

        Design noDesigner = design(code());
        noDesigner.setDesigner(null);
        BizException e2 = assertThrows(BizException.class, () -> service.save(noDesigner));
        assertTrue(e2.getMessage().contains("设计师"));

        Design noStyle = design(code());
        noStyle.setStyleType1(null);
        BizException e3 = assertThrows(BizException.class, () -> service.save(noStyle));
        assertTrue(e3.getMessage().contains("款式"));

        String c = code();
        Design ok = design(c);
        assertTrue(service.save(ok));
        assertNotNull(ok.getId());
        assertEquals("DRAFT", service.getById(ok.getId()).getDesignStatus());

        Design dup = design(c);
        BizException e4 = assertThrows(BizException.class, () -> service.save(dup));
        assertTrue(e4.getMessage().contains("已存在"));
    }

    @Test
    @DisplayName("状态机：发布后不可删、编辑已发布须变更说明并回退草稿、归档原因必填")
    void statusMachine() {
        Design d = design(code());
        service.save(d);
        String id = d.getId();

        service.publish(id);
        assertEquals("PUBLISHED", service.getById(id).getDesignStatus());
        assertThrows(BizException.class, () -> service.removeById(id));

        Design editNoRemark = design(d.getDesignCode());
        editNoRemark.setId(id);
        editNoRemark.setStyleDesc(P + "改款");
        BizException e = assertThrows(BizException.class, () -> service.updateById(editNoRemark));
        assertTrue(e.getMessage().contains("变更说明"));

        Design edit = design(d.getDesignCode());
        edit.setId(id);
        edit.setStyleDesc(P + "改款");
        edit.setRemark(P + "首次发布后调整");
        assertTrue(service.updateById(edit));
        Design after = service.getById(id);
        assertEquals("DRAFT", after.getDesignStatus());
        assertEquals(P + "改款", after.getStyleDesc());
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_DesignVersion WHERE DsId = ? AND IsCurrent = 1", Integer.class, id));

        service.publish(id);
        assertThrows(BizException.class, () -> service.archive(id, " "));
        service.archive(id, P + "停产归档");
        assertEquals("ARCHIVED", service.getById(id).getDesignStatus());
        Design editArchived = design(d.getDesignCode());
        editArchived.setId(id);
        assertThrows(BizException.class, () -> service.updateById(editArchived));

        service.restore(id);
        assertEquals("DRAFT", service.getById(id).getDesignStatus());
    }

    @Test
    @DisplayName("版本：创建快照需说明，修改后回滚恢复快照并切换当前版本")
    void versionRollback() {
        Design d = design(code());
        d.setStyleDesc(P + "原始描述");
        service.save(d);
        String id = d.getId();

        assertThrows(BizException.class, () -> service.createVersion(id, " ", null));
        var v1 = service.createVersion(id, P + "首版", P + "tester");
        assertEquals("V1.0", v1.getVersionNo());

        Design mod = service.getById(id);
        mod.setStyleDesc(P + "修改后描述");
        assertTrue(service.updateById(mod));
        assertEquals(P + "修改后描述", service.getById(id).getStyleDesc());

        service.rollback(id, v1.getId());
        assertEquals(P + "原始描述", service.getById(id).getStyleDesc());
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_DesignVersion WHERE DsId = ? AND IsCurrent = 1 AND Id = ?",
                Integer.class, id, v1.getId()));
    }
}
