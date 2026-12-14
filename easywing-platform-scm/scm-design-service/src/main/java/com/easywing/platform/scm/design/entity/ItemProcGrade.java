package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemProcGrade 实体
 * <p>
 * 对应表 <code>EXT_ItemProcGrade</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProcGrade")
public class ItemProcGrade extends ScmBaseEntity {

    /**
     * ProcGrade
     */
    @TableField("ProcGrade")
    private String procGrade;

    /**
     * HourlySalary
     */
    @TableField("HourlySalary")
    private Double hourlySalary;

    /**
     * ProcRequire
     */
    @TableField("ProcRequire")
    private String procRequire;

    /**
     * ProcDesc
     */
    @TableField("ProcDesc")
    private String procDesc;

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

