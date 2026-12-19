package com.easywing.platform.scm.system.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 邮件（SMTP）投递器 单元测试（扩展需求 9）
 * <p>
 * 注入假传输层，不产生真实 SMTP 连接；验证配置解析、收件人解析、主题提取与失败处理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
class EmailSenderTest {

    /** 记录调用参数 */
    static class FakeTransport implements MailTransport {
        String host;
        int port;
        String username;
        String password;
        boolean ssl;
        String from;
        List<String> to = new ArrayList<>();
        String subject;
        String content;
        String error;

        @Override
        public void send(
                String host,
                int port,
                String username,
                String password,
                boolean ssl,
                String from,
                List<String> to,
                String subject,
                String content) {
            if (error != null) throw new MailException(error, new RuntimeException(error));
            this.host = host;
            this.port = port;
            this.username = username;
            this.password = password;
            this.ssl = ssl;
            this.from = from;
            this.to = to;
            this.subject = subject;
            this.content = content;
        }
    }

    /** 默认配置：host/port/ssl/from/账号/授权码由 yaml 注入，这里模拟 */
    private EmailMessageSender sender(MailTransport t) {
        return new EmailMessageSender(
                t,
                "smtp.example-mail.com",
                465,
                true,
                "scm-noreply@example-mail.com",
                "scm-noreply@example-mail.com",
                "PLACEHOLDER-AUTH-CODE");
    }

    private MessageChannelConfig config(String account, String secret, String att4) {
        MessageChannelConfig c = new MessageChannelConfig();
        c.setChannelType("EMAIL");
        c.setAccount(account);
        c.setSecretKey(secret);
        c.setAtt4(att4);
        return c;
    }

    @Test
    @DisplayName("使用 yaml 默认 SMTP 配置发送成功")
    void sendWithDefaultConfig() {
        FakeTransport t = new FakeTransport();
        MessageSender.SendOutcome r =
                sender(t).send(config("scm@company.com", "auth-code", null), "buyer@company.com", "报表已生成\n明细见附件");

        assertTrue(r.success());
        assertEquals("smtp.example-mail.com", t.host);
        assertEquals(465, t.port);
        assertTrue(t.ssl);
        assertEquals("scm-noreply@example-mail.com", t.from, "from 优先取 yaml 默认");
        assertEquals("scm@company.com", t.username);
        assertEquals("auth-code", t.password);
        assertEquals(List.of("buyer@company.com"), t.to);
        assertEquals("报表已生成", t.subject, "主题取正文首行");
    }

    @Test
    @DisplayName("渠道 Att4 覆盖 host/port/ssl/from")
    void att4OverridesDefaults() {
        FakeTransport t = new FakeTransport();
        MessageSender.SendOutcome r = sender(t)
                .send(
                        config(
                                "a@b.com",
                                "p",
                                "{\"host\":\"smtp.other.com\",\"port\":587,\"ssl\":false,\"from\":\"noreply@other.com\"}"),
                        "x@y.com",
                        "主题行\n正文");

        assertTrue(r.success());
        assertEquals("smtp.other.com", t.host);
        assertEquals(587, t.port);
        assertFalse(t.ssl, "Att4 指定 ssl=false 应生效");
        assertEquals("noreply@other.com", t.from);
    }

    @Test
    @DisplayName("多个收件人支持逗号/分号/空白分隔并去重")
    void multipleReceivers() {
        FakeTransport t = new FakeTransport();
        MessageSender.SendOutcome r =
                sender(t).send(config("a@b.com", "p", null), "a@x.com,b@x.com; c@x.com  a@x.com", "通知");

        assertTrue(r.success());
        assertEquals(List.of("a@x.com", "b@x.com", "c@x.com"), t.to);
    }

    @Test
    @DisplayName("收件人格式非法时拒绝发送")
    void invalidReceiver() {
        FakeTransport t = new FakeTransport();
        MessageSender.SendOutcome r = sender(t).send(config("a@b.com", "p", null), "not-an-email", "通知");

        assertFalse(r.success());
        assertTrue(r.reason().contains("格式非法"));
        assertEquals(null, t.host, "校验失败不应发起连接");
    }

    @Test
    @DisplayName("收件人为空 / SMTP 主机为空 时拒绝")
    void missingConfig() {
        FakeTransport t = new FakeTransport();
        assertFalse(sender(t).send(config("a@b.com", "p", null), "", "x").success());

        // 默认 host 也置空
        EmailMessageSender noHost = new EmailMessageSender(t, "", 465, true, "", "u", "p");
        MessageSender.SendOutcome r = noHost.send(config("a@b.com", "p", null), "x@y.com", "x");
        assertFalse(r.success());
        assertTrue(r.reason().contains("SMTP 主机未配置"));
    }

    @Test
    @DisplayName("SMTP 发送异常转换为失败原因")
    void transportFailure() {
        FakeTransport t = new FakeTransport();
        t.error = "SMTP 发送失败: Authentication failed";
        MessageSender.SendOutcome r = sender(t).send(config("a@b.com", "bad", null), "x@y.com", "通知");

        assertFalse(r.success());
        assertTrue(r.reason().contains("Authentication failed"));
    }

    @Test
    @DisplayName("账号与授权码缺省时回落 yaml 默认值")
    void fallbackToDefaultAccount() {
        FakeTransport t = new FakeTransport();
        // 渠道未配置 Account/SecretKey
        MessageSender.SendOutcome r = sender(t).send(config("", "", null), "x@y.com", "通知");

        assertTrue(r.success());
        assertEquals("scm-noreply@example-mail.com", t.username, "应回落默认账号");
        assertEquals("PLACEHOLDER-AUTH-CODE", t.password, "应回落默认授权码");
    }

    @Test
    @DisplayName("账号与授权码均未配置（默认也为空）时拒绝发送")
    void noAccountAndNoDefault() {
        FakeTransport t = new FakeTransport();
        EmailMessageSender noAuth = new EmailMessageSender(t, "smtp.x.com", 465, true, "a@b.com", "", "");

        MessageSender.SendOutcome r = noAuth.send(config("", "", null), "x@y.com", "通知");

        assertFalse(r.success());
        assertTrue(r.reason().contains("账号与授权码未配置"));
    }

    @Test
    @DisplayName("主题提取：超长截断、空正文用默认主题")
    void subjectExtraction() {
        EmailMessageSender s = sender(new FakeTransport());
        assertEquals("[SCM] 通知", s.subjectOf(""));
        String longLine = "A".repeat(200);
        assertEquals(80, s.subjectOf(longLine + "\n正文").length(), "主题应截断至 80 字符");
    }
}
