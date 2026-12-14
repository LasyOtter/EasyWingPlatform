package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * TakeDeliveryQualityCheckRD 实体
 * <p>
 * 对应表 <code>PDC_TakeDeliveryQualityCheckRD</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_TakeDeliveryQualityCheckRD")
public class TakeDeliveryQualityCheckRD extends ScmBaseEntity {

    /**
     * PdcTakeDeliveryId
     */
    @TableField("PdcTakeDeliveryId")
    private String pdcTakeDeliveryId;

    /**
     * CheckResult
     */
    @TableField("CheckResult")
    private String checkResult;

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
     * QuestionDesc
     */
    @TableField("QuestionDesc")
    private String questionDesc;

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

