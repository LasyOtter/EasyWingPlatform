package com.easywing.platform.scm.system.notify;

import java.util.List;
import java.util.Properties;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 基于 Spring Mail 的 SMTP 传输实现
 * <p>
 * 每次发送按传入配置构造 {@link JavaMailSenderImpl}，无需全局单例固定服务器，
 * 以支持多渠道（不同 SMTP 服务器）并存。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class SmtpMailTransport implements MailTransport {

    /** 连接/读写超时（毫秒） */
    private static final String TIMEOUT = "10000";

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
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setDefaultEncoding("UTF-8");
        if (StringUtils.hasText(username)) {
            sender.setUsername(username);
            sender.setPassword(password);
        }

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(StringUtils.hasText(username)));
        props.put("mail.smtp.connectiontimeout", TIMEOUT);
        props.put("mail.smtp.timeout", TIMEOUT);
        props.put("mail.smtp.writetimeout", TIMEOUT);
        if (ssl) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        } else {
            // 587 等端口使用 STARTTLS
            props.put("mail.smtp.starttls.enable", "true");
        }

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to.toArray(new String[0]));
        msg.setSubject(subject);
        msg.setText(content);

        try {
            sender.send(msg);
        } catch (Exception e) {
            throw new MailException("SMTP 发送失败: " + e.getMessage(), e);
        }
    }
}
