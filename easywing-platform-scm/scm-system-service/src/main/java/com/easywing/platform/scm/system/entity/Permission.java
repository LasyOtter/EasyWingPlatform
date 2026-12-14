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
 * Permission 实体
 * <p>
 * 对应表 <code>SYS_Permission</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_Permission")
public class Permission implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * Code
     */
    @TableField("Code")
    private String code;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * Rank
     */
    @TableField("Rank")
    private Integer rank;

    /**
     * CreatedBy
     */
    @TableField("CreatedBy")
    private Integer createdBy;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

    /**
     * UpdatedBy
     */
    @TableField("UpdatedBy")
    private Integer updatedBy;

    /**
     * UpdatedOn
     */
    @TableField("UpdatedOn")
    private LocalDateTime updatedOn;

}

