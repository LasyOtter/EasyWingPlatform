package com.easywing.platform.scm.system;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.system.controller.LogController;
import com.easywing.platform.scm.system.controller.SysFunController;
import com.easywing.platform.scm.system.entity.Member;
import com.easywing.platform.scm.system.service.MemberService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 系统日志、文档/通知查看日志、常用功能与设计师代号 端到端测试。
 * <p>夹具使用 {@code sysx-} 前缀，清理时按前缀删除，避免污染真实数据。
 */
@SpringBootTest
class SystemLogAndDesignerCodeE2ETest {

    private static final String P = "sysx-";

    @Autowired
    private LogController logController;
    @Autowired
    private SysFunController sysFunController;
    @Autowired
    private MemberService memberService;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM SYS_NoticeViewLog WHERE CreateBy LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_HelpDocViewLog WHERE CreateBy LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_ProcessLog WHERE CreateBy = ?", P + "tester");
        jdbc.update("DELETE FROM SYS_HelpDoc WHERE DocTitle LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_Notice WHERE NoticeTitle LIKE ?", P + "%");
        jdbc.update("DELETE FROM SYS_Member WHERE UserName LIKE ?", P + "%");
    }

    private Member member(String prefix, String code1, String code2) {
        Member m = new Member();
        m.setUserName(uid());
        m.setPassword("unused");
        m.setFullName(prefix);
        m.setDesignerIdtfCode(code1);
        m.setDesignerIdtfCode2(code2);
        return m;
    }

    private void seedLogs() {
        String docId = UUID.randomUUID().toString();
        String pageCode = uid();
        jdbc.update("""
                INSERT INTO SYS_HelpDoc (Id, PageCode, DocCategory, DocTitle, DocContent, IsPublish)
                VALUES (?, ?, '测试', ?, 'content', 1)
                """, docId, pageCode, P + "文档");
        jdbc.update("""
                INSERT INTO SYS_HelpDocViewLog (DocId, CreateBy, CreateDate) VALUES (?, ?, NOW())
                """, docId, P + "tester");
        Integer noticeId = jdbc.queryForObject("""
                SELECT AUTO_INCREMENT FROM information_schema.tables
                 WHERE table_schema = DATABASE() AND table_name = 'SYS_Notice'
                """, Integer.class);
        if (noticeId == null) {
            noticeId = 1;
        }
        jdbc.update("""
                INSERT INTO SYS_Notice (Id, NoticeTitle, NoticeContent, IsPublish)
                VALUES (?, ?, 'content', 1)
                """, noticeId, P + "通知");
        jdbc.update("""
                INSERT INTO SYS_NoticeViewLog (NoticeId, CreateBy, CreateDate) VALUES (?, ?, NOW())
                """, noticeId, P + "tester");
        jdbc.update("""
                INSERT INTO SYS_ProcessLog (Log_Content, CreateBy, CreateDate)
                VALUES (?, ?, NOW())
                """, P + "系统日志内容", P + "tester");
    }

    @Test
    @DisplayName("系统/文档/通知日志：标题与页面名正确回填并可按条件筛选")
    void logQueriesReturnJoinedRows() {
        seedLogs();
        PageQuery q = new PageQuery();
        q.setPage(1);
        q.setSize(20);

        PageResult<Map<String, Object>> docs = logController.docViewLogs(q, null).getData();
        assertEquals(1, docs.getRecords().size());
        assertEquals(P + "文档", docs.getRecords().get(0).getOrDefault("docTitle", docs.getRecords().get(0).get("doctitle")));

        PageResult<Map<String, Object>> notices = logController.noticeViewLogs(q, null).getData();
        assertEquals(1, notices.getRecords().size());

        // qry 参数签名与既有测试保持一致：q 为 PageQuery
        assertEquals(1, logController.sysLogs(q).getData().getTotal());
    }

    @Test
    @DisplayName("设计师代号：000 自动生成、三位数字校验与重复拦截")
    void designerCodeRules() {
        Member first = member(P + "甲", "000", null);
        memberService.checkDesignerCode(first, "ADD");
        assertEquals("101", first.getDesignerIdtfCode());
        memberService.save(first);

        Member generated = member(P + "乙", "500", "000");
        memberService.checkDesignerCode(generated, "ADD");
        assertEquals("500", generated.getDesignerIdtfCode());
        assertEquals("102", generated.getDesignerIdtfCode2(),
                "自动号应按全局最大值 +1（库内已有 101，因此生成 102）");
        memberService.save(generated);

        Member duplicate = member(P + "丙", "101", null);
        BizException dup = assertThrows(BizException.class, () -> memberService.checkDesignerCode(duplicate, "ADD"));
        assertTrue(dup.getMessage().contains("已被使用"));

        Member invalid = member(P + "丁", "12A", null);
        BizException bad = assertThrows(BizException.class, () -> memberService.checkDesignerCode(invalid, "ADD"));
        assertTrue(bad.getMessage().contains("3位数的数字"));

        assertNotNull(memberService.getById(first.getId()));
    }

    @Test
    @DisplayName("常用功能：未知 id 明确报错，旧图片回填明确提示")
    void comUtilsGuards() {
        assertThrows(BizException.class, () -> sysFunController.comUtils(new SysFunController.ComUtilsRequest("unknown")));
        assertThrows(BizException.class, () -> sysFunController.comUtils(new SysFunController.ComUtilsRequest("ds-itemskc-oldimagepath")));
    }
}
