package com.easywing.platform.scm.system.notify;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 钉钉 自定义机器人投递器（扩展需求 9）
 * <p>
 * 配置约定：`Account` = 机器人 Webhook（含 https://oapi.dingtalk.com/robot/send?access_token=xxx），
 * `SecretKey` = 加签密钥（以 SEC 开头；未开启加签可留空）。
 * 签名：HmacSHA256(secret, timestamp + "\n" + secret) → Base64 → URLEncode，参数 timestamp/sign 追加到 URL。
 * 成功判定：HTTP 2xx 且响应 errcode == 0。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class DingTalkMessageSender implements MessageSender {

    public static final String CHANNEL = "DINGTALK";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final WebhookPoster poster;
    private final java.util.function.LongSupplier clock;

    @org.springframework.beans.factory.annotation.Autowired
    public DingTalkMessageSender(WebhookPoster poster) {
        this(poster, System::currentTimeMillis);
    }

    /** 便于测试注入固定时钟 */
    DingTalkMessageSender(WebhookPoster poster, java.util.function.LongSupplier clock) {
        this.poster = poster;
        this.clock = clock;
    }

    @Override
    public String channelType() {
        return CHANNEL;
    }

    @Override
    public SendOutcome send(MessageChannelConfig config, String receiver, String content) {
        String webhook = config.getAccount();
        if (!StringUtils.hasText(webhook)) {
            return SendOutcome.fail("钉钉 Webhook 未配置（Account 应为机器人 Webhook 地址）");
        }
        String url = webhook;
        long timestamp = clock.getAsLong();
        String secret = config.getSecretKey();
        if (StringUtils.hasText(secret)) {
            try {
                String sign = sign(secret, timestamp);
                url = webhook + (webhook.contains("?") ? "&" : "?")
                        + "timestamp=" + timestamp + "&sign=" + sign;
            } catch (Exception e) {
                return SendOutcome.fail("钉钉加签失败: " + e.getMessage());
            }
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
            return SendOutcome.fail("钉钉消息序列化失败: " + e.getMessage());
        }

        try {
            String resp = poster.postJson(url, json);
            return parseResult(resp);
        } catch (WebhookPoster.WebhookException e) {
            return SendOutcome.fail(e.getMessage());
        }
    }

    /** 解析钉钉响应：{"errcode":0,"errmsg":"ok"} */
    SendOutcome parseResult(String resp) {
        if (!StringUtils.hasText(resp)) {
            return SendOutcome.fail("钉钉返回为空");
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
            return new SendOutcome(false, "钉钉返回错误 " + errcode + ": " + errmsg, detail);
        } catch (Exception e) {
            return SendOutcome.fail("钉钉响应解析失败: " + truncate(resp));
        }
    }

    /** 钉钉加签：Base64(HmacSHA256(secret, timestamp+"\n"+secret)) 后 URLEncode */
    static String sign(String secret, long timestamp) throws Exception {
        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
        return URLEncoder.encode(Base64.getEncoder().encodeToString(signData), StandardCharsets.UTF_8);
    }

    private String truncate(String s) {
        return s == null ? "" : (s.length() > 200 ? s.substring(0, 200) + "..." : s);
    }
}
