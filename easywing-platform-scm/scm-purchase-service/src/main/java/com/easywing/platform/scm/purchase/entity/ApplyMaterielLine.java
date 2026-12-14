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
 * ApplyMaterielLine 实体
 * <p>
 * 对应表 <code>PO_ApplyMaterielLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_ApplyMaterielLine")
public class ApplyMaterielLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * PoMaterielId
     */
    @TableField("PoMaterielId")
    private String poMaterielId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * DesignCode
     */
    @TableField("DesignCode")
    private String designCode;

    /**
     * IsUrgent
     */
    @TableField("IsUrgent")
    private Boolean isUrgent;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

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

}

