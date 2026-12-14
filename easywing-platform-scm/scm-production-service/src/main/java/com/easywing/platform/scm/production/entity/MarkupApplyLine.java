package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MarkupApplyLine 实体
 * <p>
 * 对应表 <code>PDC_MarkupApplyLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_MarkupApplyLine")
public class MarkupApplyLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * IsPermanentPrice
     */
    @TableField("IsPermanentPrice")
    private Boolean isPermanentPrice;

    /**
     * OrderCatagory
     */
    @TableField("OrderCatagory")
    private String orderCatagory;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * OrderName
     */
    @TableField("OrderName")
    private String orderName;

    /**
     * VdShortName
     */
    @TableField("VdShortName")
    private String vdShortName;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * OldPrice
     */
    @TableField("OldPrice")
    private Double oldPrice;

    /**
     * UnitQty
     */
    @TableField("UnitQty")
    private Double unitQty;

    /**
     * NewPrice
     */
    @TableField("NewPrice")
    private Double newPrice;

    /**
     * PriceLevel1
     */
    @TableField("PriceLevel1")
    private Double priceLevel1;

    /**
     * PriceLevel2
     */
    @TableField("PriceLevel2")
    private Double priceLevel2;

    /**
     * PriceLevel3
     */
    @TableField("PriceLevel3")
    private Double priceLevel3;

    /**
     * PriceLevel4
     */
    @TableField("PriceLevel4")
    private Double priceLevel4;

    /**
     * PriceLevel5
     */
    @TableField("PriceLevel5")
    private Double priceLevel5;

    /**
     * MarkupReason
     */
    @TableField("MarkupReason")
    private String markupReason;

    /**
     * UpDownCategory
     */
    @TableField("UpDownCategory")
    private String upDownCategory;

    /**
     * Wastage
     */
    @TableField("Wastage")
    private Double wastage;

}

