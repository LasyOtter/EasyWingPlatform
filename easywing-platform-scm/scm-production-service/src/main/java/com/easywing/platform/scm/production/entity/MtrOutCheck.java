package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MtrOutCheck 实体
 * <p>
 * 对应表 <code>PDC_MtrOutCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_MtrOutCheck")
public class MtrOutCheck extends ScmBaseEntity {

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
     * RelOrderNum
     */
    @TableField("RelOrderNum")
    private String relOrderNum;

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
     * CheckEnt
     */
    @TableField("CheckEnt")
    private String checkEnt;

    /**
     * RptNum
     */
    @TableField("RptNum")
    private String rptNum;

    /**
     * IngredientShow
     */
    @TableField("IngredientShow")
    private String ingredientShow;

    /**
     * IngredientSeri
     */
    @TableField("IngredientSeri")
    private String ingredientSeri;

    /**
     * IngredientAdd
     */
    @TableField("IngredientAdd")
    private String ingredientAdd;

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
     * ReceiveDate
     */
    @TableField("ReceiveDate")
    private LocalDateTime receiveDate;

    /**
     * IngredientResult
     */
    @TableField("IngredientResult")
    private String ingredientResult;

    /**
     * PhResult
     */
    @TableField("PhResult")
    private String phResult;

    /**
     * HchoResult
     */
    @TableField("HchoResult")
    private String hchoResult;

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

}

