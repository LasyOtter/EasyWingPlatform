package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * BomMtrOutCheck 实体
 * <p>
 * 对应表 <code>DS_BomMtrOutCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_BomMtrOutCheck")
public class BomMtrOutCheck extends ScmBaseEntity {

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * OrganizationId
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * MtrCatagory
     */
    @TableField("MtrCatagory")
    private String mtrCatagory;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * OldVdMtrId
     */
    @TableField("OldVdMtrId")
    private String oldVdMtrId;

    /**
     * DevBomLineId
     */
    @TableField("DevBomLineId")
    private String devBomLineId;

    /**
     * IsNeedCheck
     */
    @TableField("IsNeedCheck")
    private Boolean isNeedCheck;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * ToCheckStatus
     */
    @TableField("ToCheckStatus")
    private String toCheckStatus;

    /**
     * ToCheckDate
     */
    @TableField("ToCheckDate")
    private LocalDateTime toCheckDate;

    /**
     * ToCheckUser
     */
    @TableField("ToCheckUser")
    private String toCheckUser;

    /**
     * CheckModifyBy
     */
    @TableField("CheckModifyBy")
    private String checkModifyBy;

    /**
     * CheckModifyDate
     */
    @TableField("CheckModifyDate")
    private LocalDateTime checkModifyDate;

    /**
     * OperateRemark
     */
    @TableField("OperateRemark")
    private String operateRemark;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * AuditStatus
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

    /**
     * AuditUser
     */
    @TableField("AuditUser")
    private String auditUser;

    /**
     * AuditStep
     */
    @TableField("AuditStep")
    private String auditStep;

    /**
     * AuditStepNext
     */
    @TableField("AuditStepNext")
    private String auditStepNext;

}

