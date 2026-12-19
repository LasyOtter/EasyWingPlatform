package com.easywing.platform.scm.system.notify;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 通用 HTTP 短信网关投递器（扩展需求 9，不绑定厂商）
 * <p>
 * 配置约定（`Msg_ChannelConfig`）：
 * <ul>
 *   <li>`Account`：HTTP 地址模板，含占位符 `{mobile}` `{content}`（及可选 `{key}`），
 *       例：`https://sms.example.com/send?user=abc&amp;pass={key}&amp;phone={mobile}&amp;msg={content}`</li>
 *   <li>`SecretKey`：密码/令牌，替换 `{key}`；无鉴权可填占位值（表要求非空）</li>
 * </ul>
 * 请求方式与成功判定（放入 `Att4`，JSON，均可省略）：
 * <pre>
 * {"method":"POST_FORM","successKeyword":"ok","successPath":"status","successValue":"0"}
 * </pre>
 * <ul>
 *   <li>`method`：GET（默认，参数已拼在 URL）/ POST_FORM / POST_JSON</li>
 *   <li>`successKeyword`：响应体包含该关键字即判成功</li>
 *   <li>`successPath` + `successValue`：从 JSON 响应按点号路径取值比对，如 status=0</li>
 * </ul>
 * 均未配置成功判定时，HTTP 2xx 即判成功（通用网关最常见形态）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class SmsMessageSender implements MessageSender {

    public static final String CHANNEL = "SMS";

    private static final Pattern VAR = Pattern.compile("\\{(mobile|content|key)}");
    private static final com.fasterxml.jackson.databind.ObjectMapper MAPPER =
            new com.fasterxml.jackson.databind.ObjectMapper();

    private final WebhookPoster poster;

    public SmsMessageSender(WebhookPoster poster) {
        this.poster = poster;
    }

    @Override
    public String channelType() {
        return CHANNEL;
    }

    @Override
    public SendOutcome send(MessageChannelConfig config, String receiver, String content) {
        String urlTemplate = config.getAccount();
        if (!StringUtils.hasText(urlTemplate)) {
            return SendOutcome.fail("短信网关地址未配置（Account 应为含 {mobile}/{content} 的 URL 模板）");
        }
        if (!StringUtils.hasText(receiver)) {
            return SendOutcome.fail("接收人（手机号）必填");
        }
        Map<String, Object> cfg = parseOptions(config.getAtt4());
        String method = String.valueOf(cfg.getOrDefault("method", "GET")).toUpperCase();
        // GET 依赖 URL 传参，必须含占位符；POST 方式参数走请求体，URL 可不含占位符
        if ("GET".equals(method) && !urlTemplate.contains("{mobile}") && !urlTemplate.contains("{content}")) {
            return SendOutcome.fail("GET 方式短信网关地址模板需包含 {mobile} 与 {content} 占位符");
        }

        String url = fill(urlTemplate, receiver, content, config.getSecretKey());
        String resp;
        try {
            switch (method) {
                case "POST_JSON" -> {
                    Map<String, Object> body = new LinkedHashMap<>();
                    body.put("mobile", receiver);
                    body.put("content", content);
                    resp = poster.postJson(url, MAPPER.writeValueAsString(body));
                }
                case "POST_FORM" -> {
                    Map<String, String> form = new LinkedHashMap<>();
                    form.put("mobile", receiver);
                    form.put("content", content);
                    resp = poster.postForm(url, form);
                }
                default -> resp = poster.get(url);
            }
        } catch (WebhookPoster.WebhookException e) {
            return SendOutcome.fail(e.getMessage());
        } catch (Exception e) {
            return SendOutcome.fail("短信网关调用失败: " + e.getMessage());
        }

        return judge(resp, cfg);
    }

    /** 按成功判定配置解析结果 */
    SendOutcome judge(String resp, Map<String, Object> cfg) {
        String keyword = cfg.get("successKeyword") instanceof String s ? s : null;
        String path = cfg.get("successPath") instanceof String s ? s : null;
        String expected = cfg.get("successValue") == null ? null : String.valueOf(cfg.get("successValue"));

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("response", truncate(resp));

        if (keyword != null) {
            boolean ok = resp != null && resp.contains(keyword);
            return new SendOutcome(ok, ok ? null : "响应未包含成功关键字: " + keyword, detail);
        }
        if (path != null && expected != null) {
            String actual = readPath(resp, path);
            boolean ok = expected.equals(actual);
            detail.put("pathValue", actual);
            return new SendOutcome(ok, ok ? null : "响应 " + path + "=" + actual + "，期望 " + expected, detail);
        }
        // 未配置判定：HTTP 2xx 即成功（到此处说明请求未抛异常）
        return SendOutcome.ok(detail);
    }

    /** URL 模板变量替换（值做 URL 编码） */
    String fill(String template, String mobile, String content, String key) {
        Matcher m = VAR.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String name = m.group(1);
            String value =
                    switch (name) {
                        case "mobile" -> mobile;
                        case "content" -> content;
                        case "key" -> key == null ? "" : key;
                        default -> "";
                    };
            m.appendReplacement(sb, Matcher.quoteReplacement(encode(value)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private String encode(String v) {
        return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8);
    }

    /** 读取 JSON 点号路径，如 data.status */
    private String readPath(String resp, String path) {
        if (!StringUtils.hasText(resp)) {
            return null;
        }
        try {
            com.fasterxml.jackson.databind.JsonNode node = MAPPER.readTree(resp);
            for (String p : path.split("\\.")) {
                if (node == null || node.isMissingNode()) {
                    return null;
                }
                node = node.path(p);
            }
            return node == null || node.isMissingNode() ? null : node.asText();
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseOptions(String json) {
        if (!StringUtils.hasText(json)) {
            return Map.of();
        }
        try {
            return MAPPER.readValue(json, Map.class);
        } catch (Exception e) {
            // 配置非法不阻断投递，按默认 GET 处理
            return Map.of();
        }
    }

    private String truncate(String s) {
        return s == null ? "" : (s.length() > 200 ? s.substring(0, 200) + "..." : s);
    }
}
