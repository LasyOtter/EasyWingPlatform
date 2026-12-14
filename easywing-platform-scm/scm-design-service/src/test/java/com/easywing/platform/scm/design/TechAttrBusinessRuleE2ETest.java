package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.entity.TechAttr;
import com.easywing.platform.scm.design.service.TechAttrService;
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
 * 技术属性 业务规则 端到端测试（移植自原 `DS/DesignTeahAttrController`）
 * <p>
 * 覆盖原系统 4 条规则：
 * <ol>
 *   <li>设计款号必须存在，否则「设计款号不存在！」</li>
 *   <li>同一「设计 + 颜色」唯一</li>
 *   <li>同款尺码号型必须一致</li>
 *   <li>新增时回填设计的 OrgId / OrganizationId</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class TechAttrBusinessRuleE2ETest {

    private static final String P = "ta-";

    @Autowired
    private TechAttrService service;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_TechAttr WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
    }

    private String design() {
        String id = uid();
        jdbc.update("INSERT INTO DS_Design (Id, DesignCode, OrgId, OrganizationId) VALUES (?, ?, 11, 22)",
                id, "DC" + id.substring(3, 11));
        return id;
    }

    private String color() {
        String id = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (?, ?, ?, 1)",
                id, "色" + id.substring(3, 7), "C" + id.substring(3, 7));
        return id;
    }

    private TechAttr attr(String dsId, String colorId) {
        TechAttr e = new TechAttr();
        e.setDsId(dsId);
        e.setColorId(colorId);
        e.setTechGPerMeter(150d);
        return e;
    }

    @Test
    @DisplayName("正常新增：回填 OrgId/OrganizationId，审核状态初始为 0")
    void saveFillsOrg() {
        String dsId = design();
        TechAttr e = attr(dsId, color());
        service.save(e);

        TechAttr saved = service.getById(e.getId());
        assertNotNull(saved.getId());
        assertEquals(11, saved.getOrgId(), "应回填设计 OrgId");
        assertEquals(22, saved.getOrganizationId(), "应回填设计 OrganizationId");
        assertEquals(0, saved.getAuditStatus(), "审核状态应为未开始");
    }

    @Test
    @DisplayName("设计款号不存在 → 拒绝")
    void rejectUnknownDesign() {
        BizException ex = assertThrows(BizException.class,
                () -> service.save(attr(uid(), color())));
        assertTrue(ex.getMessage().contains("设计款号不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("同设计+颜色 重复 → 拒绝")
    void rejectDuplicate() {
        String dsId = design();
        String colorId = color();
        service.save(attr(dsId, colorId));

        BizException ex = assertThrows(BizException.class,
                () -> service.save(attr(dsId, colorId)));
        assertTrue(ex.getMessage().contains("已存在"), ex.getMessage());
    }

    @Test
    @DisplayName("同设计不同颜色 → 允许")
    void allowDifferentColor() {
        String dsId = design();
        service.save(attr(dsId, color()));
        TechAttr other = attr(dsId, color());
        service.save(other);
        assertNotNull(other.getId());
    }

    @Test
    @DisplayName("同款尺码号型不一致 → 拒绝")
    void rejectInconsistentBaseSize() {
        String dsId = design();
        TechAttr first = attr(dsId, color());
        first.setTechBaseSizeId("SIZE-A");
        service.save(first);

        TechAttr second = attr(dsId, color());
        second.setTechBaseSizeId("SIZE-B");
        BizException ex = assertThrows(BizException.class, () -> service.save(second));
        assertTrue(ex.getMessage().contains("尺码号型请保持一致"), ex.getMessage());
    }

    @Test
    @DisplayName("同款相同尺码号型 → 允许")
    void allowConsistentBaseSize() {
        String dsId = design();
        TechAttr first = attr(dsId, color());
        first.setTechBaseSizeId("SIZE-A");
        service.save(first);

        TechAttr second = attr(dsId, color());
        second.setTechBaseSizeId("SIZE-A");
        service.save(second);
        assertNotNull(second.getId());
    }

    @Test
    @DisplayName("编辑时改为重复颜色 → 拒绝")
    void rejectUpdateToDuplicate() {
        String dsId = design();
        String c1 = color();
        String c2 = color();
        TechAttr a = attr(dsId, c1);
        service.save(a);
        TechAttr b = attr(dsId, c2);
        service.save(b);

        TechAttr patch = new TechAttr();
        patch.setId(b.getId());
        patch.setColorId(c1);
        patch.setTechGPerMeter(120d);

        BizException ex = assertThrows(BizException.class, () -> service.updateById(patch));
        assertTrue(ex.getMessage().contains("已存在"), ex.getMessage());
    }

    @Test
    @DisplayName("techGPerMeter 为负 → 拒绝")
    void rejectNegativeGPerMeter() {
        TechAttr e = attr(design(), color());
        e.setTechGPerMeter(-1d);
        BizException ex = assertThrows(BizException.class, () -> service.save(e));
        assertTrue(ex.getMessage().contains("不可为负"), ex.getMessage());
    }
}
