package com.easywing.platform.scm.system.notify;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;

import java.util.Map;

/**
 * 消息投递器（扩展需求 9）
 * <p>
 * 每种渠道类型一个实现，由 {@code MessageChannelService} 按渠道类型分派。
 * 实现需自行处理配置校验、HTTP 调用与失败原因，不得抛异常（由调用方统一记日志）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MessageSender {

    /** 对应 Msg_ChannelConfig.ChannelType */
    String channelType();

    /**
     * 投递一条文本消息。
     *
     * @param config   渠道配置（account=机器人 key/token，secretKey=签名密钥，可为空）
     * @param receiver 接收人（群机器人场景可忽略，仅记日志）
     * @param content  消息正文
     * @return 投递结果
     */
    SendOutcome send(MessageChannelConfig config, String receiver, String content);

    /** 投递结果 */
    record SendOutcome(boolean success, String reason, Map<String, Object> detail) {

        public static SendOutcome ok(Map<String, Object> detail) {
            return new SendOutcome(true, null, detail);
        }

        public static SendOutcome fail(String reason) {
            return new SendOutcome(false, reason, Map.of());
        }
    }
}
