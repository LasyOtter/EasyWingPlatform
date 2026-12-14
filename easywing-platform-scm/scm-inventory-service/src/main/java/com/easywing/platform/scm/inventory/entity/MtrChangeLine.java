package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MtrChangeLine 实体
 * <p>
 * 对应表 <code>MTR_MtrChangeLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_MtrChangeLine")
public class MtrChangeLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeaderId
     */
    @TableField("HeaderId")
    private String headerId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * ItemSkc
     */
    @TableField("ItemSkc")
    private String itemSkc;

    /**
     * OldItemPrice
     */
    @TableField("OldItemPrice")
    private Double oldItemPrice;

    /**
     * NewItemPrice
     */
    @TableField("NewItemPrice")
    private Double newItemPrice;

    /**
     * OldBillCost
     */
    @TableField("OldBillCost")
    private Double oldBillCost;

    /**
     * NewBillCost
     */
    @TableField("NewBillCost")
    private Double newBillCost;

    /**
     * OldDispersePrice
     */
    @TableField("OldDispersePrice")
    private Double oldDispersePrice;

    /**
     * NewDispersePrice
     */
    @TableField("NewDispersePrice")
    private Double newDispersePrice;

    /**
     * OldDisperseQty
     */
    @TableField("OldDisperseQty")
    private Double oldDisperseQty;

    /**
     * NewDisperseQty
     */
    @TableField("NewDisperseQty")
    private Double newDisperseQty;

    /**
     * OldIsUseDispersePriceCpt
     */
    @TableField("OldIsUseDispersePriceCpt")
    private Boolean oldIsUseDispersePriceCpt;

}

