package com.easywing.platform.scm.system.notify;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 企业微信 群机器人投递器（扩展需求 9）
 * <p>
 * 配置约定：`Account` = 机器人 Webhook
 * （https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxx），`SecretKey` 预留（群机器人不需要）可留空。
 * 消息体：{"msgtype":"text","text":{"content":"..."}}；成功判定：errcode == 0。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class WeChatMessageSender implements MessageSender {

    public static final String CHANNEL = "WECHAT";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final WebhookPoster poster;

    public WeChatMessageSender(WebhookPoster poster) {
        this.poster = poster;
    }

    @Override
    public String channelType() {
        return CHANNEL;
    }

    @Override
    public SendOutcome send(MessageChannelConfig config, String receiver, String content) {
        String webhook = config.getAccount();
        if (!StringUtils.hasText(webhook)) {
            return SendOutcome.fail("企业微信 Webhook 未配置（Account 应为群机器人 Webhook 地址）");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        Map<String, Object> text = new LinkedHashMap<>();
        text.put("content", content);
        body.put("msgtype", "text");
        body.put("text", text);

        String json;
        try {
            json = MAPPER.writeValueAsString(body);
        } catch (Exception e) {
            return SendOutcome.fail("企业微信消息序列化失败: " + e.getMessage());
        }

        try {
            String resp = poster.postJson(webhook, json);
            return parseResult(resp);
        } catch (WebhookPoster.WebhookException e) {
            return SendOutcome.fail(e.getMessage());
        }
    }

    /** 解析企业微信响应：{"errcode":0,"errmsg":"ok"} */
    SendOutcome parseResult(String resp) {
        if (!StringUtils.hasText(resp)) {
            return SendOutcome.fail("企业微信返回为空");
        }
        try {
            JsonNode node = MAPPER.readTree(resp);
            int errcode = node.path("errcode").asInt(-1);
            String errmsg = node.path("errmsg").asText("");
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("errcode", errcode);
            detail.put("errmsg", errmsg);
            if (errcode == 0) {
                return SendOutcome.ok(detail);
            }
            return new SendOutcome(false, "企业微信返回错误 " + errcode + ": " + errmsg, detail);
        } catch (Exception e) {
            return SendOutcome.fail("企业微信响应解析失败: " + truncate(resp));
        }
    }

    private String truncate(String s) {
        return s == null ? "" : (s.length() > 200 ? s.substring(0, 200) + "..." : s);
    }
}
