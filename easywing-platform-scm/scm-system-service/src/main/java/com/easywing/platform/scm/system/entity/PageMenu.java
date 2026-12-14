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
 * PageMenu 实体
 * <p>
 * 对应表 <code>SYS_PageMenu</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_PageMenu")
public class PageMenu implements Serializable {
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
     * Url
     */
    @TableField("Url")
    private String url;

    /**
     * ParentId
     */
    @TableField("ParentId")
    private Integer parentId;

    /**
     * Icon
     */
    @TableField("Icon")
    private String icon;

    /**
     * Level
     */
    @TableField("Level")
    private Integer level;

    /**
     * Rank
     */
    /** Rank 是 MySQL 8 保留字，需用反引号转义，否则生成的 SQL 语法错误 */
    @TableField("`Rank`")
    private Integer rank;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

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

    /**
     * QueryKeyword
     */
    @TableField("QueryKeyword")
    private String queryKeyword;

}

