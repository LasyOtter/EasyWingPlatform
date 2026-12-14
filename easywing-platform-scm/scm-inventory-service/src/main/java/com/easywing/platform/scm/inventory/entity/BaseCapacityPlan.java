package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * BaseCapacityPlan 实体
 * <p>
 * 对应表 <code>WARN_BaseCapacityPlan</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_BaseCapacityPlan")
public class BaseCapacityPlan extends ScmBaseEntity {

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * Season
     */
    @TableField("Season")
    private String season;

    /**
     * StyleType
     */
    @TableField("StyleType")
    private String styleType;

    /**
     * MthCapacity
     */
    @TableField("MthCapacity")
    private Integer mthCapacity;

    /**
     * CapacityCoefficient
     */
    @TableField("CapacityCoefficient")
    private Double capacityCoefficient;

    /**
     * AllotPer
     */
    @TableField("AllotPer")
    private Double allotPer;

    /**
     * 审核状态：0待提交 1审核中 2退回 3通过 4拒绝（Record_Audit 语义）
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

    /**
     * 当前审核人
     */
    @TableField("AuditUser")
    private String auditUser;

    /**
     * 当前审核步骤
     */
    @TableField("AuditStep")
    private String auditStep;

    /**
     * 下一审核步骤
     */
    @TableField("AuditStepNext")
    private String auditStepNext;

}

