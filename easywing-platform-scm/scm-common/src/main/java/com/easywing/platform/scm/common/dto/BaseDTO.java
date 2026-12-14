package com.easywing.platform.scm.common.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO 基类（API 文档 §2）：审计字段 camelCase 映射
 * <p>CreateBy->createdBy、CreateDate->createdTime、ModifyBy->updatedBy、ModifyDate->updatedTime、Remark->remark。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public abstract class BaseDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 创建人（CreateBy） */
    private String createdBy;

    /** 创建时间（CreateDate，ISO 8601） */
    private LocalDateTime createdTime;

    /** 修改人（ModifyBy） */
    private String updatedBy;

    /** 修改时间（ModifyDate，ISO 8601） */
    private LocalDateTime updatedTime;

    /** 备注（Remark） */
    private String remark;
}
