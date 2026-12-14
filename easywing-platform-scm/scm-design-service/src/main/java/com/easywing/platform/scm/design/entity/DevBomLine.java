package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * BOM明细 实体
 * <p>
 * 对应表 <code>DS_DevBomLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DevBomLine")
public class DevBomLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MtrCatagory
     */
    @TableField("MtrCatagory")
    private String mtrCatagory;

    /**
     * IsCustom
     */
    @TableField("IsCustom")
    private Integer isCustom;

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
     * UsePart
     */
    @TableField("UsePart")
    private String usePart;

    /**
     * UseNum
     */
    @TableField("UseNum")
    private Double useNum;

    /**
     * ItemUseNum
     */
    @TableField("ItemUseNum")
    private Double itemUseNum;

    /**
     * NewUseNum
     */
    @TableField("NewUseNum")
    private Double newUseNum;

    /**
     * EffectiveMtrWidth
     */
    @TableField("EffectiveMtrWidth")
    private Double effectiveMtrWidth;

    /**
     * IsCountDis
     */
    @TableField("IsCountDis")
    private Boolean isCountDis;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * ExpirationDate
     */
    @TableField("ExpirationDate")
    private LocalDateTime expirationDate;

    /**
     * Wastage
     */
    @TableField("Wastage")
    private Double wastage;

    /**
     * WashingShrinkage_Z
     */
    @TableField("WashingShrinkage_Z")
    private Double washingShrinkageZ;

    /**
     * WashingShrinkage_H
     */
    @TableField("WashingShrinkage_H")
    private Double washingShrinkageH;

    /**
     * WashingShrinkage_Z_Y
     */
    @TableField("WashingShrinkage_Z_Y")
    private Double washingShrinkageZY;

    /**
     * WashingShrinkage_H_Y
     */
    @TableField("WashingShrinkage_H_Y")
    private Double washingShrinkageHY;

    /**
     * WashingShrinkage_Z_H
     */
    @TableField("WashingShrinkage_Z_H")
    private Double washingShrinkageZH;

    /**
     * WashingShrinkage_H_H
     */
    @TableField("WashingShrinkage_H_H")
    private Double washingShrinkageHH;

    /**
     * WashingShrinkageModifyBy
     */
    @TableField("WashingShrinkageModifyBy")
    private String washingShrinkageModifyBy;

    /**
     * WashingShrinkageModifyDate
     */
    @TableField("WashingShrinkageModifyDate")
    private LocalDateTime washingShrinkageModifyDate;

    /**
     * FromBomLineId
     */
    @TableField("FromBomLineId")
    private String fromBomLineId;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * MtrChangeLogHis
     */
    @TableField("MtrChangeLogHis")
    private String mtrChangeLogHis;

}

