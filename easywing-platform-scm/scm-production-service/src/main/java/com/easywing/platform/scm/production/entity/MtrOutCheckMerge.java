package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MtrOutCheckMerge 实体
 * <p>
 * 对应表 <code>PDC_MtrOutCheckMerge</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_MtrOutCheckMerge")
public class MtrOutCheckMerge extends ScmBaseEntity {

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
     * MtrOutCheckCount
     */
    @TableField("MtrOutCheckCount")
    private Integer mtrOutCheckCount;

    /**
     * RptNums
     */
    @TableField("RptNums")
    private String rptNums;

    /**
     * MtrOutCheckIds
     */
    @TableField("MtrOutCheckIds")
    private String mtrOutCheckIds;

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
     * Status
     */
    @TableField("Status")
    private String status;

    /**
     * EffBeginDate
     */
    @TableField("EffBeginDate")
    private LocalDateTime effBeginDate;

    /**
     * EffEndDate
     */
    @TableField("EffEndDate")
    private LocalDateTime effEndDate;

}

