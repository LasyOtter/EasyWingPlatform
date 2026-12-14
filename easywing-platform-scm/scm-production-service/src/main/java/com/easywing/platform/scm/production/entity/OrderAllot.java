package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商订单分配 实体
 * <p>
 * 对应表 <code>PDC_OrderAllot</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_OrderAllot")
public class OrderAllot extends ScmBaseEntity {

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * ProcessCatagory
     */
    @TableField("ProcessCatagory")
    private String processCatagory;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * Merchandiser
     */
    @TableField("Merchandiser")
    private String merchandiser;

    /**
     * QC
     */
    @TableField("QC")
    @JsonProperty("qC")
    private String qC;

    /**
     * IsVdConfirm
     */
    @TableField("IsVdConfirm")
    private Boolean isVdConfirm;

    /**
     * VdConfirmUser
     */
    @TableField("VdConfirmUser")
    private String vdConfirmUser;

    /**
     * VdConfirmDate
     */
    @TableField("VdConfirmDate")
    private LocalDateTime vdConfirmDate;

    /**
     * IsVdConfirmFirst
     */
    @TableField("IsVdConfirmFirst")
    private Boolean isVdConfirmFirst;

    /**
     * VdConfirmUserFirst
     */
    @TableField("VdConfirmUserFirst")
    private String vdConfirmUserFirst;

    /**
     * VdConfirmDateFirst
     */
    @TableField("VdConfirmDateFirst")
    private LocalDateTime vdConfirmDateFirst;

    /**
     * IsPrintFlag
     */
    @TableField("IsPrintFlag")
    private Boolean isPrintFlag;

    /**
     * PrintFlagUser
     */
    @TableField("PrintFlagUser")
    private String printFlagUser;

    /**
     * PrintFlagDate
     */
    @TableField("PrintFlagDate")
    private LocalDateTime printFlagDate;

}

