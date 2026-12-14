package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MessageSendLog 实体
 * <p>消息发送日志（扩展需求 9）。失败可重试，连续失败标记 MANUAL（需人工处理）。
 *
 * 对应表 <code>Msg_SendLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Msg_SendLog")
public class MessageSendLog extends ScmBaseEntity {

    /**
     * 消息ID
     */
    @TableField("MessageId")
    private String messageId;

    /**
     * 关联渠道（Msg_ChannelConfig.Id）
     */
    @TableField("ChannelId")
    private String channelId;

    /**
     * 渠道类型
     */
    @TableField("ChannelType")
    private String channelType;

    /**
     * 消息模板/报表任务
     */
    @TableField("TemplateId")
    private String templateId;

    /**
     * 接收人
     */
    @TableField("Receiver")
    private String receiver;

    /**
     * 消息内容
     */
    @TableField("Content")
    private String content;

    /**
     * 状态：PENDING/SUCCESS/FAILED/MANUAL
     */
    @TableField("Status")
    private String status;

    /**
     * 失败原因
     */
    @TableField("FailReason")
    private String failReason;

    /**
     * 重试次数
     */
    @TableField("RetryCount")
    private Integer retryCount;

    /**
     * 发送时间
     */
    @TableField("SendTime")
    private LocalDateTime sendTime;

}
