package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import com.easywing.platform.scm.design.service.DevBomHeaderService;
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
 * BOM 管理业务规则 端到端测试（移植自原 `DS/BomController`）
 * <p>
 * 覆盖原系统 6 条真实规则：
 * <ol>
 *   <li>颜色必须存在于 BASE_Color</li>
 *   <li>颜色禁用时不可使用</li>
 *   <li>设计款号必须存在，并回填 OrgId/OrganizationId</li>
 *   <li>同一「设计+颜色+样板类别」唯一</li>
 *   <li>审核未开始/已驳回才可编辑删除</li>
 *   <li>大货 BOM 已下单/已有首单预处理时禁止删除与改色</li>
 * </ol>
 * 夹具统一 {@code bom-} 前缀，前后清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class DevBomBusinessRuleE2ETest {

    private static final String P = "bom-";

    @Autowired
    private DevBomHeaderService service;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_DevBomLine WHERE HeadId IN (SELECT HeadId FROM DS_DevBomHeader WHERE DsId LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_DevBomHeader WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemSkc WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_Color WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductLine WHERE ItemSkcId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_AutoProduct1 WHERE ItemSkcId LIKE ?", P + "%");
    }

    /** 造设计档案（含 OrgId/OrganizationId） */
    private String design() {
        String id = uid();
        jdbc.update("INSERT INTO DS_Design (Id, DesignCode, OrgId, OrganizationId) VALUES (?, ?, 7, 9)",
                id, "DC-" + id.substring(4, 12));
        return id;
    }

    /** 造可用颜色 */
    private String color(boolean enabled) {
        String id = uid();
        jdbc.update("INSERT INTO BASE_Color (Id, Name, Code, IsEnabled) VALUES (?, ?, ?, ?)",
                id, "色" + id.substring(4, 8), "C" + id.substring(4, 8), enabled ? 1 : 0);
        return id;
    }

    /** 造商品 SKC */
    private String skc(String dsId, String colorId) {
        String id = uid();
        jdbc.update("INSERT INTO DS_ItemSkc (Id, ItemSkc, DsId, ColorId, IsEnabled) VALUES (?, ?, ?, ?, 1)",
                id, "SKC" + id.substring(4, 10), dsId, colorId);
        return id;
    }

    private DevBomHeader bom(String dsId, String colorId) {
        DevBomHeader e = new DevBomHeader();
        e.setDsId(dsId);
        e.setColorId(colorId);
        e.setCategory("齐色样");
        return e;
    }

    @Test
    @DisplayName("正常新增：默认「开发」状态，回填 OrgId/OrganizationId")
    void saveFillsDesignOrg() {
        String dsId = design();
        DevBomHeader e = bom(dsId, color(true));
        service.save(e);

        DevBomHeader saved = service.getById(e.getHeadId());
        assertNotNull(saved.getHeadId());
        assertEquals("开发", saved.getBomStatus(), "新建 BOM 应为开发状态");
        assertEquals(0, saved.getAuditStatus(), "新建 BOM 审核状态应为未开始");
        assertEquals(7, saved.getOrgId(), "应回填设计 OrgId");
        assertEquals(9, saved.getOrganizationId(), "应回填设计 OrganizationId");
    }

    @Test
    @DisplayName("颜色不存在 → 拒绝")
    void rejectUnknownColor() {
        BizException ex = assertThrows(BizException.class, () -> service.save(bom(design(), uid())));
        assertTrue(ex.getMessage().contains("请确认您输入的颜色是否正确"), ex.getMessage());
    }

    @Test
    @DisplayName("颜色已禁用 → 拒绝")
    void rejectDisabledColor() {
        BizException ex = assertThrows(BizException.class, () -> service.save(bom(design(), color(false))));
        assertTrue(ex.getMessage().contains("颜色已禁用"), ex.getMessage());
    }

    @Test
    @DisplayName("设计款号不存在 → 拒绝")
    void rejectUnknownDesign() {
        BizException ex = assertThrows(BizException.class, () -> service.save(bom(uid(), color(true))));
        assertTrue(ex.getMessage().contains("设计款号不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("同设计+颜色+样板类别 重复 → 拒绝")
    void rejectDuplicate() {
        String dsId = design();
        String colorId = color(true);
        service.save(bom(dsId, colorId));

        BizException ex = assertThrows(BizException.class, () -> service.save(bom(dsId, colorId)));
        assertTrue(ex.getMessage().contains("不可重复添加"), ex.getMessage());
    }

    @Test
    @DisplayName("样板类别不同 → 允许并存")
    void allowDifferentCategory() {
        String dsId = design();
        String colorId = color(true);
        service.save(bom(dsId, colorId));
        DevBomHeader other = bom(dsId, colorId);
        other.setCategory("大货样");
        service.save(other);
        assertNotNull(other.getHeadId());
    }

    @Test
    @DisplayName("审核中状态不可编辑（原 IsAuditUnStartOrBack 规则）")
    void rejectEditWhenAuditing() {
        String dsId = design();
        DevBomHeader e = bom(dsId, color(true));
        service.save(e);

        jdbc.update("UPDATE DS_DevBomHeader SET AuditStatus = 1 WHERE HeadId = ?", e.getHeadId());

        DevBomHeader patch = bom(dsId, e.getColorId());
        patch.setHeadId(e.getHeadId());
        BizException ex = assertThrows(BizException.class, () -> service.updateById(patch));
        assertTrue(ex.getMessage().contains("当前审核状态不能编辑"), ex.getMessage());
    }

    @Test
    @DisplayName("审核中状态不可删除")
    void rejectDeleteWhenAuditing() {
        DevBomHeader e = bom(design(), color(true));
        service.save(e);

        jdbc.update("UPDATE DS_DevBomHeader SET AuditStatus = 2 WHERE HeadId = ?", e.getHeadId());

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getHeadId()));
        assertTrue(ex.getMessage().contains("当前审核状态不能删除"), ex.getMessage());
    }

    @Test
    @DisplayName("大货 BOM 已下单 → 禁止删除")
    void rejectDeleteWhenOrdered() {
        String dsId = design();
        String colorId = color(true);
        DevBomHeader e = bom(dsId, colorId);
        service.save(e);
        jdbc.update("UPDATE DS_DevBomHeader SET BomStatus = '大货' WHERE HeadId = ?", e.getHeadId());

        String skcId = skc(dsId, colorId);
        jdbc.update("INSERT INTO PO_ProductLine (LineId, HeadId, ItemSkcId) VALUES (?, ?, ?)",
                uid(), uid(), skcId);

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getHeadId()));
        assertTrue(ex.getMessage().contains("已下单，不能删除"), ex.getMessage());
    }

    @Test
    @DisplayName("大货 BOM 已有未取消首单预处理 → 禁止删除")
    void rejectDeleteWhenPreOrdered() {
        String dsId = design();
        String colorId = color(true);
        DevBomHeader e = bom(dsId, colorId);
        service.save(e);
        jdbc.update("UPDATE DS_DevBomHeader SET BomStatus = '大货' WHERE HeadId = ?", e.getHeadId());

        String skcId = skc(dsId, colorId);
        jdbc.update("INSERT INTO PO_AutoProduct1 (Id, ItemSkcId, ChangeStatus) VALUES (?, ?, '进行中')", uid(), skcId);

        BizException ex = assertThrows(BizException.class, () -> service.removeById(e.getHeadId()));
        assertTrue(ex.getMessage().contains("已有首单预处理"), ex.getMessage());
    }

    @Test
    @DisplayName("首单预处理已取消 → 允许删除")
    void allowDeleteWhenPreOrderCancelled() {
        String dsId = design();
        String colorId = color(true);
        DevBomHeader e = bom(dsId, colorId);
        service.save(e);
        jdbc.update("UPDATE DS_DevBomHeader SET BomStatus = '大货' WHERE HeadId = ?", e.getHeadId());

        String skcId = skc(dsId, colorId);
        jdbc.update("INSERT INTO PO_AutoProduct1 (Id, ItemSkcId, ChangeStatus) VALUES (?, ?, '已取消')", uid(), skcId);

        service.removeById(e.getHeadId());
        assertEquals(0, service.lambdaQuery().eq(DevBomHeader::getHeadId, e.getHeadId()).count());
    }
}
