package com.easywing.platform.scm.system.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * MessageSendLogDTO（API 文档 §13，数据库表 `Msg_SendLog`）
 * <p>规划扩展表：仓内暂无实体/DDL，本类仅作 §13 camelCase 契约占位，补实体后在此加 fromEntity。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MessageSendLogDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** messageId */
    private String messageId;

    /** channelId */
    private String channelId;

    /** channelType */
    private String channelType;

    /** templateId */
    private String templateId;

    /** receiver */
    private String receiver;

    /** content */
    private String content;

    /** status */
    private String status;

    /** failReason */
    private String failReason;

    /** retryCount */
    private Integer retryCount;

    /** sendTime */
    private LocalDateTime sendTime;
}
