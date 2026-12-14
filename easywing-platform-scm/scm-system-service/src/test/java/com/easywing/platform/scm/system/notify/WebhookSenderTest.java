package com.easywing.platform.scm.system.notify;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 微信/钉钉 投递器单元测试（扩展需求 9）
 * <p>
 * 注入假 WebhookPoster，不产生真实外呼；验证请求体、签名参数与响应解析。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
class WebhookSenderTest {

    /** 记录调用并返回预设响应 */
    static class FakePoster implements WebhookPoster {
        String lastUrl;
        String lastBody;
        String response;
        RuntimeException error;

        FakePoster(String response) {
            this.response = response;
        }

        @Override
        public String postJson(String url, String jsonBody) {
            lastUrl = url;
            lastBody = jsonBody;
            if (error != null) throw error;
            return response;
        }

        @Override
        public String postForm(String url, java.util.Map<String, String> form) {
            lastUrl = url;
            lastBody = form.toString();
            if (error != null) throw error;
            return response;
        }

        @Override
        public String get(String url) {
            lastUrl = url;
            if (error != null) throw error;
            return response;
        }
    }

    private MessageChannelConfig config(String type, String account, String secret) {
        MessageChannelConfig c = new MessageChannelConfig();
        c.setChannelType(type);
        c.setAccount(account);
        c.setSecretKey(secret);
        return c;
    }

    // ---------------------------------------------------------------- 钉钉

    @Test
    @DisplayName("钉钉：成功响应 errcode=0 判成功，请求体为 text 消息")
    void dingTalkSuccess() {
        FakePoster poster = new FakePoster("{\"errcode\":0,\"errmsg\":\"ok\"}");
        DingTalkMessageSender sender = new DingTalkMessageSender(poster, () -> 1700000000000L);

        MessageSender.SendOutcome r = sender.send(
                config("DINGTALK", "https://oapi.dingtalk.com/robot/send?access_token=abc", null),
                "group", "测试内容");

        assertTrue(r.success());
        assertTrue(poster.lastBody.contains("\"msgtype\":\"text\""));
        assertTrue(poster.lastBody.contains("测试内容"));
        assertFalse(poster.lastUrl.contains("timestamp="), "未配密钥不应追加签名参数");
    }

    @Test
    @DisplayName("钉钉：配密钥时追加 timestamp 与 sign，且签名可复算")
    void dingTalkSigned() throws Exception {
        FakePoster poster = new FakePoster("{\"errcode\":0,\"errmsg\":\"ok\"}");
        long ts = 1700000000000L;
        DingTalkMessageSender sender = new DingTalkMessageSender(poster, () -> ts);

        MessageSender.SendOutcome r = sender.send(
                config("DINGTALK", "https://oapi.dingtalk.com/robot/send?access_token=abc", "SECxxxx"),
                "group", "hi");

        assertTrue(r.success());
        assertTrue(poster.lastUrl.contains("&timestamp=" + ts));
        assertTrue(poster.lastUrl.contains("&sign="));
        // 独立复算签名并比对
        String expected = DingTalkMessageSender.sign("SECxxxx", ts);
        assertTrue(poster.lastUrl.contains("sign=" + expected));
    }

    @Test
    @DisplayName("钉钉：errcode 非 0 判失败并带错误信息")
    void dingTalkError() {
        FakePoster poster = new FakePoster("{\"errcode\":310000,\"errmsg\":\"sign not match\"}");
        DingTalkMessageSender sender = new DingTalkMessageSender(poster, () -> 1L);

        MessageSender.SendOutcome r = sender.send(
                config("DINGTALK", "https://oapi.dingtalk.com/robot/send?access_token=abc", "SECxxxx"),
                "group", "hi");

        assertFalse(r.success());
        assertTrue(r.reason().contains("310000"));
        assertTrue(r.reason().contains("sign not match"));
    }

    @Test
    @DisplayName("钉钉：Webhook 未配置 / HTTP 异常 均返回失败原因")
    void dingTalkFailures() {
        DingTalkMessageSender sender = new DingTalkMessageSender(new FakePoster("{}"), () -> 1L);
        assertFalse(sender.send(config("DINGTALK", "", null), "g", "x").success());

        FakePoster poster = new FakePoster("x");
        poster.error = new WebhookPoster.WebhookException("HTTP 403: forbidden", 403, java.util.Map.of());
        DingTalkMessageSender s2 = new DingTalkMessageSender(poster, () -> 1L);
        MessageSender.SendOutcome r = s2.send(config("DINGTALK", "https://x", null), "g", "x");
        assertFalse(r.success());
        assertTrue(r.reason().contains("403"));
    }

    // ---------------------------------------------------------------- 企业微信

    @Test
    @DisplayName("企业微信：成功响应 errcode=0 判成功，请求体为 text 消息")
    void weChatSuccess() {
        FakePoster poster = new FakePoster("{\"errcode\":0,\"errmsg\":\"ok\"}");
        WeChatMessageSender sender = new WeChatMessageSender(poster);

        MessageSender.SendOutcome r = sender.send(
                config("WECHAT", "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=abc", null),
                "group", "报表已生成");

        assertTrue(r.success());
        assertTrue(poster.lastBody.contains("\"msgtype\":\"text\""));
        assertTrue(poster.lastBody.contains("报表已生成"));
        assertEquals("https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=abc", poster.lastUrl);
    }

    @Test
    @DisplayName("企业微信：invalid webhook 错误码判失败")
    void weChatError() {
        FakePoster poster = new FakePoster("{\"errcode\":93000,\"errmsg\":\"invalid webhook url\"}");
        WeChatMessageSender sender = new WeChatMessageSender(poster);

        MessageSender.SendOutcome r = sender.send(
                config("WECHAT", "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=bad", null),
                "g", "x");

        assertFalse(r.success());
        assertTrue(r.reason().contains("93000"));
    }

    @Test
    @DisplayName("企业微信：Webhook 未配置返回失败")
    void weChatNoAccount() {
        WeChatMessageSender sender = new WeChatMessageSender(new FakePoster("{}"));
        assertFalse(sender.send(config("WECHAT", "  ", null), "g", "x").success());
    }

    @Test
    @DisplayName("投递器注册：channelType 为大写枚举值")
    void channelTypes() {
        List<String> types = new ArrayList<>();
        types.add(new DingTalkMessageSender(new FakePoster("{}"), () -> 1L).channelType());
        types.add(new WeChatMessageSender(new FakePoster("{}")).channelType());
        assertEquals(List.of("DINGTALK", "WECHAT"), types);
    }
}
