package com.easywing.platform.scm.system;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.system.controller.DbController;
import com.easywing.platform.scm.system.controller.HelpDocController;
import com.easywing.platform.scm.system.controller.MenuVisitLogController;
import com.easywing.platform.scm.system.controller.PageMenuController;
import com.easywing.platform.scm.system.entity.HelpDoc;
import com.easywing.platform.scm.system.entity.PageMenu;
import com.easywing.platform.scm.system.service.HelpDocService;
import com.easywing.platform.scm.system.service.PageMenuService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 系统设置域 端到端测试
 * <ul>
 *   <li>数据库表浏览（原 Admin3/Db）：表列表 / 字段 / 数据，表名白名单防注入</li>
 *   <li>菜单访问汇总（原 Monitor/MenuVisitSum）</li>
 *   <li>帮助文档发布与浏览量（原 User/Doc）</li>
 *   <li>菜单搜索名重建（原 SysFun/updatemenuquerykeyword）</li>
 * </ul>
 */
@SpringBootTest
class SystemAdminE2ETest {

    private static final String P = "sysadm-";

    @Autowired
    private DbController dbController;
    @Autowired
    private MenuVisitLogController menuVisitLogController;
    @Autowired
    private HelpDocController helpDocController;
    @Autowired
    private PageMenuController pageMenuController;
    @Autowired
    private HelpDocService helpDocService;
    @Autowired
    private PageMenuService pageMenuService;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM SYS_HelpDoc WHERE DocTitle LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_MenuVisitLog WHERE MenuName LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_PageMenu WHERE Name LIKE ?", P + "%");
    }

    // ==================== 数据库表浏览 ====================

    @Test
    @DisplayName("表列表可查且包含核心表")
    void listTables() {
        List<Map<String, Object>> tables = dbController.tables(null).getData();
        assertFalse(tables.isEmpty());
        assertTrue(tables.stream().anyMatch(m -> "BASE_Color".equalsIgnoreCase(String.valueOf(m.get("tbName")))),
                "应包含 BASE_Color 表");
    }

    @Test
    @DisplayName("表字段可查：BASE_Color 含 IsEnabled")
    void listColumns() {
        List<Map<String, Object>> cols = dbController.columns("BASE_Color").getData();
        assertFalse(cols.isEmpty());
        assertTrue(cols.stream().anyMatch(m -> "IsEnabled".equalsIgnoreCase(String.valueOf(m.get("fieldName")))));
    }

    @Test
    @DisplayName("表数据只读分页")
    void browseRows() {
        Map<String, Object> r = dbController.rows("BASE_Color", 1, 5).getData();
        assertEquals("BASE_Color", r.get("table"));
        assertNotNull(r.get("total"));
        assertTrue(((List<?>) r.get("records")).size() <= 5);
    }

    @Test
    @DisplayName("非法表名拒绝（防注入）")
    void rejectIllegalTableName() {
        assertThrows(BizException.class, () -> dbController.columns("BASE_Color; DROP TABLE x"));
        assertThrows(BizException.class, () -> dbController.rows("base-color", 1, 10));
        assertThrows(BizException.class, () -> dbController.columns("不存在的表"));
    }

    // ==================== 菜单访问汇总 ====================

    @Test
    @DisplayName("菜单访问汇总：整体与按菜单分组")
    void menuVisitSummary() {
        for (int i = 0; i < 3; i++) {
            jdbc.update("""
                    INSERT INTO SYS_MenuVisitLog (MenuId, MenuName, UserId, UserName, CreatedOn)
                    VALUES (900, ?, 1, 'u1', NOW())
                    """, P + "菜单A");
        }
        jdbc.update("""
                INSERT INTO SYS_MenuVisitLog (MenuId, MenuName, UserId, UserName, CreatedOn)
                VALUES (901, ?, 2, 'u2', NOW())
                """, P + "菜单B");

        List<Map<String, Object>> all = menuVisitLogController.summary(null, null, null).getData();
        assertFalse(all.isEmpty());
        Number recCount = (Number) all.get(0).get("recCount");
        assertTrue(recCount.longValue() >= 4);

        List<Map<String, Object>> byMenu = menuVisitLogController.summary("menu", null, null).getData();
        assertFalse(byMenu.isEmpty());
        assertTrue(byMenu.stream().anyMatch(m -> String.valueOf(m.get("menuName")).contains(P + "菜单A")));
    }

    // ==================== 帮助文档 ====================

    private String helpDoc(String title) {
        HelpDoc d = new HelpDoc();
        d.setDocTitle(title);
        d.setPageCode("page-" + title);
        d.setIsPublish(false);
        d.setPageView(0);
        helpDocService.save(d);
        return d.getId();
    }

    @Test
    @DisplayName("发布帮助文档：置 isPublish 并写发布时间")
    void publishHelpDoc() {
        String id = helpDoc(P + "手册一");
        helpDocController.publish(id, true);

        HelpDoc saved = helpDocService.getById(id);
        assertEquals(Boolean.TRUE, saved.getIsPublish());
        assertNotNull(saved.getPublishDate());
        assertNotNull(saved.getPublishDateLast());
    }

    @Test
    @DisplayName("下架帮助文档：置 isPublish=false")
    void unpublishHelpDoc() {
        String id = helpDoc(P + "手册二");
        helpDocController.publish(id, true);
        helpDocController.publish(id, false);
        assertEquals(Boolean.FALSE, helpDocService.getById(id).getIsPublish());
    }

    @Test
    @DisplayName("浏览量自增且并发安全（SQL 自增）")
    void recordViewIncrements() {
        String id = helpDoc(P + "手册三");
        helpDocController.view(id);
        helpDocController.view(id);
        helpDocController.view(id);
        assertEquals(3, helpDocService.getById(id).getPageView());
    }

    @Test
    @DisplayName("发布不存在的文档拒绝")
    void publishUnknownDoc() {
        assertThrows(BizException.class, () -> helpDocController.publish("no-such-id", true));
    }

    // ==================== 菜单搜索名重建 ====================

    @Test
    @DisplayName("菜单搜索名重建为全路径")
    void rebuildQueryKeyword() {
        PageMenu top = new PageMenu();
        top.setName(P + "一级");
        top.setLevel(1);
        top.setParentId(0);
        pageMenuService.save(top);

        PageMenu child = new PageMenu();
        child.setName(P + "二级");
        child.setLevel(2);
        child.setParentId(top.getId());
        pageMenuService.save(child);

        Map<String, Object> r = pageMenuController.rebuildQueryKeyword().getData();
        assertNotNull(r.get("updated"));

        PageMenu savedChild = pageMenuService.getById(child.getId());
        assertEquals(P + "一级/" + P + "二级", savedChild.getQueryKeyword(),
                "子菜单搜索名应为「一级/二级」全路径");
    }
}
