package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MessageChannelConfig 实体
 * <p>消息渠道配置（扩展需求 9）。同类型同账号唯一；启用前须通过测试发送。
 *
 * 对应表 <code>Msg_ChannelConfig</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Msg_ChannelConfig")
public class MessageChannelConfig extends ScmBaseEntity {

    /**
     * 渠道类型：EMAIL/SMS/WECHAT/DINGTALK
     */
    @TableField("ChannelType")
    private String channelType;

    /**
     * 账号
     */
    @TableField("Account")
    private String account;

    /**
     * 密钥（加密存储，脱敏显示）
     */
    @TableField("SecretKey")
    private String secretKey;

    /**
     * 状态：ENABLED/DISABLED
     */
    @TableField("Status")
    private String status;

}
