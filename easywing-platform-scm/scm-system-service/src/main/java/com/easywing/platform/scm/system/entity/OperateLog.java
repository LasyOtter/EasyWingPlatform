package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.io.Serial;
import java.io.Serializable;

/**
 * OperateLog 实体
 * <p>
 * 对应表 <code>SYS_OperateLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_OperateLog")
public class OperateLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * UserId
     */
    @TableField("UserId")
    private Integer userId;

    /**
     * UserName
     */
    @TableField("UserName")
    private String userName;

    /**
     * Type
     */
    @TableField("Type")
    private String type;

    /**
     * Content
     */
    @TableField("Content")
    private String content;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

    /**
     * Details
     */
    @TableField("Details")
    private String details;

    /**
     * GroupCategory
     */
    @TableField("GroupCategory")
    private String groupCategory;

    /**
     * SourceId
     */
    @TableField("SourceId")
    private String sourceId;

    /**
     * SourceTable
     */
    @TableField("SourceTable")
    private String sourceTable;

    /**
     * OperCategory
     */
    @TableField("OperCategory")
    private String operCategory;

}

