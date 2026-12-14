package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Exception 实体
 * <p>
 * 对应表 <code>PDC_Exception</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_Exception")
public class Exception extends ScmBaseEntity {

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * ExceptionStatus
     */
    @TableField("ExceptionStatus")
    private String exceptionStatus;

    /**
     * ExceptionDate
     */
    @TableField("ExceptionDate")
    private LocalDateTime exceptionDate;

    /**
     * ExceptionType
     */
    @TableField("ExceptionType")
    private String exceptionType;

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
     * OrderNumEpCount
     */
    @TableField("OrderNumEpCount")
    private Integer orderNumEpCount;

    /**
     * OrderNumSkcEpCount
     */
    @TableField("OrderNumSkcEpCount")
    private Integer orderNumSkcEpCount;

    /**
     * ExceptionDesc
     */
    @TableField("ExceptionDesc")
    private String exceptionDesc;

    /**
     * ExceptionManage1
     */
    @TableField("ExceptionManage1")
    private String exceptionManage1;

    /**
     * ExceptionManage2
     */
    @TableField("ExceptionManage2")
    private String exceptionManage2;

    /**
     * ExceptionManage3
     */
    @TableField("ExceptionManage3")
    private String exceptionManage3;

    /**
     * ExceptionManage4
     */
    @TableField("ExceptionManage4")
    private String exceptionManage4;

    /**
     * ExceptionManage5
     */
    @TableField("ExceptionManage5")
    private String exceptionManage5;

    /**
     * CompleteUser
     */
    @TableField("CompleteUser")
    private String completeUser;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

}

