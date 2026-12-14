package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Org 实体
 * <p>
 * 对应表 <code>SYS_Org</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SYS_Org")
public class Org extends ScmAuditBase {

    @TableId(value = "OrgId", type = IdType.AUTO)
    private Integer orgId;

    /**
     * OrgCategory
     */
    @TableField("OrgCategory")
    private Integer orgCategory;

    /**
     * OrgName
     */
    @TableField("OrgName")
    private String orgName;

    /**
     * ParentId
     */
    @TableField("ParentId")
    private Integer parentId;

    /**
     * Level
     */
    @TableField("Level")
    private Integer level;

    /**
     * Rank
     */
    @TableField("Rank")
    private Integer rank;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

}

