package com.easywing.platform.scm.system.notify;

import java.util.List;

/**
 * 邮件传输抽象
 * <p>
 * 抽离 SMTP 连接，便于单测替换（生产用 {@link SmtpMailTransport}）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MailTransport {

    /**
     * 发送纯文本邮件。
     *
     * @param host     SMTP 主机
     * @param port     SMTP 端口
     * @param username 登录账号（可空：匿名发送）
     * @param password 授权码/密码
     * @param ssl      是否使用 SSL（true=465，false=25/587 + STARTTLS）
     * @param from     发件地址
     * @param to       收件地址列表
     * @param subject  主题
     * @param content  正文
     * @throws MailException 发送失败
     */
    void send(
            String host,
            int port,
            String username,
            String password,
            boolean ssl,
            String from,
            List<String> to,
            String subject,
            String content);

    /** 发送失败 */
    class MailException extends RuntimeException {
        public MailException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
