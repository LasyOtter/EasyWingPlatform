package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MtrReceiveLine 实体
 * <p>
 * 对应表 <code>PO_MtrReceiveLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_MtrReceiveLine")
public class MtrReceiveLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * PurchaseQty
     */
    @TableField("PurchaseQty")
    private Double purchaseQty;

    /**
     * TakeQty
     */
    @TableField("TakeQty")
    private Double takeQty;

    /**
     * UnitPrice
     */
    @TableField("UnitPrice")
    private Double unitPrice;

    /**
     * GiveQty
     */
    @TableField("GiveQty")
    private Double giveQty;

}

