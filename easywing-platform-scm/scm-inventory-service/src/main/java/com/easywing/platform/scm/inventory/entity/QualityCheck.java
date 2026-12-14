package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * QualityCheck 实体
 * <p>
 * 对应表 <code>MTR_QualityCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_QualityCheck")
public class QualityCheck extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * CheckCategory
     */
    @TableField("CheckCategory")
    private String checkCategory;

    /**
     * ApplyDate
     */
    @TableField("ApplyDate")
    private LocalDateTime applyDate;

    /**
     * ResultDate
     */
    @TableField("ResultDate")
    private LocalDateTime resultDate;

    /**
     * CheckEnt
     */
    @TableField("CheckEnt")
    private String checkEnt;

    /**
     * DeliverDate
     */
    @TableField("DeliverDate")
    private LocalDateTime deliverDate;

    /**
     * DeliverResultDate
     */
    @TableField("DeliverResultDate")
    private LocalDateTime deliverResultDate;

    /**
     * MtrIngredient
     */
    @TableField("MtrIngredient")
    private String mtrIngredient;

    /**
     * KgPerMeter
     */
    @TableField("KgPerMeter")
    private Double kgPerMeter;

    /**
     * MultipleJudge
     */
    @TableField("MultipleJudge")
    private String multipleJudge;

    /**
     * CheckResult
     */
    @TableField("CheckResult")
    private String checkResult;

    /**
     * IsLastAddOrEdit
     */
    @TableField("IsLastAddOrEdit")
    private Boolean isLastAddOrEdit;

}

