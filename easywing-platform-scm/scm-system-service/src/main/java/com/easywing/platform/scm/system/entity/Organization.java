package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Organization 实体
 * <p>
 * 对应表 <code>SYS_Organization</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SYS_Organization")
public class Organization extends ScmAuditBase {

    @TableId(value = "OrganizationId", type = IdType.AUTO)
    private Integer organizationId;

    /**
     * OrganizationName
     */
    @TableField("OrganizationName")
    private String organizationName;

    /**
     * OrganizationEnName
     */
    @TableField("OrganizationEnName")
    private String organizationEnName;

    /**
     * OrganizationVipSN
     */
    @TableField("OrganizationVipSN")
    private String organizationVipSN;

    /**
     * OrganizationTagName
     */
    @TableField("OrganizationTagName")
    private String organizationTagName;

    /**
     * OrganizationCode
     */
    @TableField("OrganizationCode")
    private String organizationCode;

    /**
     * OrganizationDesignIdtfCode
     */
    @TableField("OrganizationDesignIdtfCode")
    private String organizationDesignIdtfCode;

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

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

    /**
     * OrgName
     */
    @TableField("OrgName")
    private String orgName;

}

