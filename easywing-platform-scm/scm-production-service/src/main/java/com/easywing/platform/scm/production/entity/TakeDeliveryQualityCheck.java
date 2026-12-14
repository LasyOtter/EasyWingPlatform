package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * TakeDeliveryQualityCheck 实体
 * <p>
 * 对应表 <code>PDC_TakeDeliveryQualityCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_TakeDeliveryQualityCheck")
public class TakeDeliveryQualityCheck extends ScmBaseEntity {

    /**
     * PdcTakeDeliveryId
     */
    @TableField("PdcTakeDeliveryId")
    private String pdcTakeDeliveryId;

    /**
     * CheckCatagory
     */
    @TableField("CheckCatagory")
    private String checkCatagory;

    /**
     * CheckResult
     */
    @TableField("CheckResult")
    private String checkResult;

    /**
     * CheckMode
     */
    @TableField("CheckMode")
    private String checkMode;

    /**
     * LotNum
     */
    @TableField("LotNum")
    private Integer lotNum;

    /**
     * CheckUser
     */
    @TableField("CheckUser")
    private String checkUser;

    /**
     * CheckDate
     */
    @TableField("CheckDate")
    private LocalDateTime checkDate;

    /**
     * CheckQty
     */
    @TableField("CheckQty")
    private Integer checkQty;

    /**
     * DefectiveQty
     */
    @TableField("DefectiveQty")
    private Integer defectiveQty;

    /**
     * MtrDefectiveQty
     */
    @TableField("MtrDefectiveQty")
    private Integer mtrDefectiveQty;

    /**
     * TechDefectiveQty
     */
    @TableField("TechDefectiveQty")
    private Integer techDefectiveQty;

    /**
     * TailorDefectiveQty
     */
    @TableField("TailorDefectiveQty")
    private Integer tailorDefectiveQty;

    /**
     * PackDefectiveQty
     */
    @TableField("PackDefectiveQty")
    private Integer packDefectiveQty;

    /**
     * QuestionDesc
     */
    @TableField("QuestionDesc")
    private String questionDesc;

    /**
     * ReturnRepairDesc
     */
    @TableField("ReturnRepairDesc")
    private String returnRepairDesc;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

}

