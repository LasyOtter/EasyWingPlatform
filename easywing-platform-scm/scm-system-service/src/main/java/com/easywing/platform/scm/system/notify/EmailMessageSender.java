package com.easywing.platform.scm.system.notify;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 邮件（SMTP）投递器（扩展需求 9）
 * <p>
 * 配置约定（`Msg_ChannelConfig`）：
 * <ul>
 *   <li>`Account`：发件账号（登录用户名 / 发件地址）</li>
 *   <li>`SecretKey`：SMTP 授权码或密码</li>
 *   <li>`Att4`（可选 JSON）：`host` `port` `ssl` `from`
 *       —— 未填写时回落到 `application.yaml` 的 `scm.mail.*` 默认配置</li>
 * </ul>
 * `receiver` 支持多个收件人，以英文逗号、分号或空白分隔。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class EmailMessageSender implements MessageSender {

    public static final String CHANNEL = "EMAIL";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final MailTransport transport;

    /** 默认 SMTP 配置（未在渠道 Att4 / Account / SecretKey 提供时使用） */
    private final String defaultHost;
    private final int defaultPort;
    private final boolean defaultSsl;
    private final String defaultFrom;
    private final String defaultUsername;
    private final String defaultPassword;

    public EmailMessageSender(MailTransport transport,
                              @Value("${scm.mail.host:}") String defaultHost,
                              @Value("${scm.mail.port:465}") int defaultPort,
                              @Value("${scm.mail.ssl:true}") boolean defaultSsl,
                              @Value("${scm.mail.from:}") String defaultFrom,
                              @Value("${scm.mail.username:}") String defaultUsername,
                              @Value("${scm.mail.password:}") String defaultPassword) {
        this.transport = transport;
        this.defaultHost = defaultHost;
        this.defaultPort = defaultPort;
        this.defaultSsl = defaultSsl;
        this.defaultFrom = defaultFrom;
        this.defaultUsername = defaultUsername;
        this.defaultPassword = defaultPassword;
    }

    @Override
    public String channelType() {
        return CHANNEL;
    }

    @Override
    public SendOutcome send(MessageChannelConfig config, String receiver, String content) {
        Map<String, Object> opt = parseOptions(config.getAtt4());
        String host = str(opt.get("host"), defaultHost);
        int port = intVal(opt.get("port"), defaultPort);
        boolean ssl = boolVal(opt.get("ssl"), defaultSsl);
        String from = str(opt.get("from"), StringUtils.hasText(defaultFrom) ? defaultFrom : config.getAccount());

        if (!StringUtils.hasText(host)) {
            return SendOutcome.fail("SMTP 主机未配置（渠道 Att4.host 或 scm.mail.host）");
        }
        if (port <= 0) {
            return SendOutcome.fail("SMTP 端口非法: " + port);
        }
        if (!StringUtils.hasText(from)) {
            return SendOutcome.fail("发件地址未配置（渠道 Account/Att4.from 或 scm.mail.from）");
        }
        List<String> to = parseReceivers(receiver);
        if (to.isEmpty()) {
            return SendOutcome.fail("收件人必填");
        }
        List<String> invalid = to.stream().filter(x -> !x.contains("@")).toList();
        if (!invalid.isEmpty()) {
            return SendOutcome.fail("收件人格式非法: " + String.join(",", invalid));
        }

        // 账号/授权码：渠道配置优先，缺省回落 yaml 默认值
        String username = StringUtils.hasText(config.getAccount()) ? config.getAccount() : defaultUsername;
        String password = StringUtils.hasText(config.getSecretKey()) ? config.getSecretKey() : defaultPassword;
        if (!StringUtils.hasText(username) && !StringUtils.hasText(password)) {
            return SendOutcome.fail("SMTP 账号与授权码未配置（渠道 Account/SecretKey 或 scm.mail.username/password）");
        }

        try {
            transport.send(host, port, username, password, ssl,
                    from, to, subjectOf(content), content);
        } catch (MailTransport.MailException e) {
            return SendOutcome.fail(e.getMessage());
        } catch (Exception e) {
            return SendOutcome.fail("邮件发送异常: " + e.getMessage());
        }

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("host", host);
        detail.put("port", port);
        detail.put("ssl", ssl);
        detail.put("from", from);
        detail.put("to", to);
        return SendOutcome.ok(detail);
    }

    /** 正文首行为主题（含冒号前缀时截取），否则用默认主题 */
    String subjectOf(String content) {
        if (!StringUtils.hasText(content)) {
            return "[SCM] 通知";
        }
        String first = content.split("\\r?\\n", 2)[0].trim();
        if (first.isEmpty()) {
            return "[SCM] 通知";
        }
        return first.length() > 80 ? first.substring(0, 80) : first;
    }

    /** 支持逗号/分号/空白分隔，去重并过滤空项 */
    List<String> parseReceivers(String receiver) {
        if (!StringUtils.hasText(receiver)) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String s : Arrays.asList(receiver.split("[,;\\s]+"))) {
            String v = s.trim();
            if (!v.isEmpty() && !out.contains(v)) {
                out.add(v);
            }
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseOptions(String json) {
        if (!StringUtils.hasText(json)) {
            return Map.of();
        }
        try {
            return MAPPER.readValue(json, Map.class);
        } catch (Exception e) {
            return Map.of();
        }
    }

    private String str(Object v, String def) {
        return v instanceof String s && StringUtils.hasText(s) ? s : def;
    }

    private int intVal(Object v, int def) {
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
                return def;
            }
        }
        return def;
    }

    private boolean boolVal(Object v, boolean def) {
        if (v instanceof Boolean b) return b;
        if (v instanceof String s) return Boolean.parseBoolean(s.trim());
        return def;
    }
}
