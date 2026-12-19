package com.easywing.platform.scm.system.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 通用 HTTP 短信网关 投递器单元测试（扩展需求 9）
 * <p>
 * 注入假 HTTP 层，验证 URL 模板变量替换与编码、三种请求方式、三种成功判定。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
class SmsSenderTest {

    /** 记录调用并返回预设响应 */
    static class Recorder implements WebhookPoster {
        String method;
        String url;
        String body;
        Map<String, String> form;
        String response = "ok";
        RuntimeException error;

        @Override
        public String postJson(String url, String jsonBody) {
            this.method = "POST_JSON";
            this.url = url;
            this.body = jsonBody;
            if (error != null) throw error;
            return response;
        }

        @Override
        public String postForm(String url, Map<String, String> form) {
            this.method = "POST_FORM";
            this.url = url;
            this.form = form;
            if (error != null) throw error;
            return response;
        }

        @Override
        public String get(String url) {
            this.method = "GET";
            this.url = url;
            if (error != null) throw error;
            return response;
        }
    }

    private MessageChannelConfig config(String url, String key, String options) {
        MessageChannelConfig c = new MessageChannelConfig();
        c.setChannelType("SMS");
        c.setAccount(url);
        c.setSecretKey(key);
        c.setAtt4(options);
        return c;
    }

    @Test
    @DisplayName("GET：URL 模板替换并做 URL 编码")
    void getWithTemplate() {
        Recorder rec = new Recorder();
        SmsMessageSender sender = new SmsMessageSender(rec);

        MessageSender.SendOutcome r = sender.send(
                config(
                        "https://sms.example.com/send?user=u&pass={key}&phone={mobile}&msg={content}",
                        "p@ss word",
                        null),
                "13800001111",
                "报表已生成 100 条");

        assertTrue(r.success());
        assertEquals("GET", rec.method);
        assertTrue(rec.url.startsWith("https://sms.example.com/send?user=u&pass="));
        assertTrue(rec.url.contains("p%40ss+word"), "密钥应 URL 编码");
        assertTrue(rec.url.contains("13800001111"));
        assertTrue(rec.url.contains("%E6%8A%A5%E8%A1%A8"), "中文内容应 URL 编码");
    }

    @Test
    @DisplayName("POST_FORM：表单携带 mobile/content")
    void postForm() {
        Recorder rec = new Recorder();
        SmsMessageSender sender = new SmsMessageSender(rec);

        MessageSender.SendOutcome r = sender.send(
                config("https://sms.example.com/api/send", "k", "{\"method\":\"POST_FORM\"}"),
                "13800002222",
                "验证码 1234");

        assertTrue(r.success());
        assertEquals("POST_FORM", rec.method);
        assertEquals("13800002222", rec.form.get("mobile"));
        assertEquals("验证码 1234", rec.form.get("content"));
    }

    @Test
    @DisplayName("POST_JSON：JSON 体携带 mobile/content")
    void postJson() {
        Recorder rec = new Recorder();
        SmsMessageSender sender = new SmsMessageSender(rec);

        MessageSender.SendOutcome r = sender.send(
                config("https://sms.example.com/api/send", "k", "{\"method\":\"POST_JSON\"}"), "13800003333", "通知");

        assertTrue(r.success());
        assertEquals("POST_JSON", rec.method);
        assertTrue(rec.body.contains("\"mobile\":\"13800003333\""));
        assertTrue(rec.body.contains("通知"));
    }

    @Test
    @DisplayName("成功判定：successKeyword")
    void keywordJudge() {
        Recorder rec = new Recorder();
        rec.response = "{\"code\":0,\"msg\":\"send ok\"}";
        SmsMessageSender sender = new SmsMessageSender(rec);

        MessageSender.SendOutcome ok = sender.send(
                config("https://x/send?phone={mobile}&msg={content}", "k", "{\"successKeyword\":\"send ok\"}"),
                "13800004444",
                "hi");
        assertTrue(ok.success());

        MessageSender.SendOutcome bad = sender.send(
                config("https://x/send?phone={mobile}&msg={content}", "k", "{\"successKeyword\":\"NOT_THERE\"}"),
                "13800004444",
                "hi");
        assertFalse(bad.success());
        assertTrue(bad.reason().contains("成功关键字"));
    }

    @Test
    @DisplayName("成功判定：successPath + successValue（点号路径）")
    void pathJudge() {
        Recorder rec = new Recorder();
        rec.response = "{\"result\":{\"status\":\"0\",\"msg\":\"ok\"}}";
        SmsMessageSender sender = new SmsMessageSender(rec);

        MessageSender.SendOutcome ok = sender.send(
                config(
                        "https://x/send?phone={mobile}&msg={content}",
                        "k",
                        "{\"successPath\":\"result.status\",\"successValue\":\"0\"}"),
                "13800005555",
                "hi");
        assertTrue(ok.success());

        MessageSender.SendOutcome bad = sender.send(
                config(
                        "https://x/send?phone={mobile}&msg={content}",
                        "k",
                        "{\"successPath\":\"result.status\",\"successValue\":\"0\"}"),
                "13800005555",
                "hi");
        // 改响应模拟失败
        rec.response = "{\"result\":{\"status\":\"9\"}}";
        MessageSender.SendOutcome failed = sender.send(
                config(
                        "https://x/send?phone={mobile}&msg={content}",
                        "k",
                        "{\"successPath\":\"result.status\",\"successValue\":\"0\"}"),
                "13800005555",
                "hi");
        assertFalse(failed.success());
        assertTrue(failed.reason().contains("期望 0"));
    }

    @Test
    @DisplayName("配置校验：缺地址 / 缺手机号 / 模板缺占位符 均失败")
    void validations() {
        SmsMessageSender sender = new SmsMessageSender(new Recorder());
        assertFalse(sender.send(config("", "k", null), "138", "x").success());
        assertFalse(sender.send(config("https://x/send?phone={mobile}&msg={content}", "k", null), "", "x")
                .success());
        assertFalse(sender.send(config("https://x/send?phone=1", "k", null), "138", "x")
                .success());
    }

    @Test
    @DisplayName("HTTP 异常：返回失败原因")
    void httpError() {
        Recorder rec = new Recorder();
        rec.error = new WebhookPoster.WebhookException("HTTP 500: gateway error", 500, Map.of());
        SmsMessageSender sender = new SmsMessageSender(rec);

        MessageSender.SendOutcome r =
                sender.send(config("https://x/send?phone={mobile}&msg={content}", "k", null), "138", "x");
        assertFalse(r.success());
        assertTrue(r.reason().contains("500"));
    }
}
