package com.easywing.platform.scm.system.service;

import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.easywing.platform.scm.system.entity.MessageSendLog;

import java.util.List;
import java.util.Map;

/**
 * 消息推送渠道 服务接口（扩展需求 9）
 * <p>
 * 渠道配置 CRUD（同类型同账号唯一、密钥脱敏）、发送（写日志）、失败重试。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MessageChannelService {

    String STATUS_ENABLED = "ENABLED";
    String STATUS_DISABLED = "DISABLED";

    String SEND_PENDING = "PENDING";
    String SEND_SUCCESS = "SUCCESS";
    String SEND_FAILED = "FAILED";
    /** 连续失败达到阈值，需人工处理 */
    String SEND_MANUAL = "MANUAL";

    /** 最大自动重试次数 */
    int MAX_RETRY = 3;

    MessageChannelConfig saveChannel(MessageChannelConfig c);

    MessageChannelConfig updateChannel(MessageChannelConfig c);

    void deleteChannel(String id);

    /** 渠道列表（密钥脱敏） */
    List<Map<String, Object>> listChannels();

    /** 测试发送：校验账号/密钥配置完整性，返回是否可用与原因 */
    Map<String, Object> testChannel(String id);

    void enableChannel(String id);

    void disableChannel(String id);

    /**
     * 发送消息：按发送方式选择渠道，写 Msg_SendLog，返回 {success, messageId, status, reason}。
     * 无可用渠道时记为 FAILED 并返回原因（不抛异常，保证调用方（报表任务）可继续）。
     */
    Map<String, Object> send(String sendType, String receiver, String content, String messageId, String bizRef);

    /** 重试单条发送日志 */
    Map<String, Object> retry(String logId);

    List<MessageSendLog> listLogs(String channelType, String status, String receiver, Integer limit);
}
