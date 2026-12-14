package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MaterielLine 实体
 * <p>
 * 对应表 <code>PO_MaterielLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_MaterielLine")
public class MaterielLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * IsUrgent
     */
    @TableField("IsUrgent")
    private Boolean isUrgent;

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
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * ReqQty
     */
    @TableField("ReqQty")
    private Double reqQty;

    /**
     * UnitPrice
     */
    @TableField("UnitPrice")
    private Double unitPrice;

    /**
     * PurchaseQty
     */
    @TableField("PurchaseQty")
    private Double purchaseQty;

    /**
     * ReqStorageDate
     */
    @TableField("ReqStorageDate")
    private LocalDateTime reqStorageDate;

    /**
     * RealUnitPrice
     */
    @TableField("RealUnitPrice")
    private Double realUnitPrice;

    /**
     * RealPurchaseQty
     */
    @TableField("RealPurchaseQty")
    private Double realPurchaseQty;

    /**
     * IsFirstPo
     */
    @TableField("IsFirstPo")
    private Boolean isFirstPo;

    /**
     * IsFirstPoOfVd
     */
    @TableField("IsFirstPoOfVd")
    private Boolean isFirstPoOfVd;

}

