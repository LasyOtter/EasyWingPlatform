package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * AutoProduct1 实体
 * <p>
 * 对应表 <code>PO_AutoProduct1</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_AutoProduct1")
public class AutoProduct1 extends ScmBaseEntity {

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * OrganizationId
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * ChannelCategory
     */
    @TableField("ChannelCategory")
    private String channelCategory;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * Positioning
     */
    @TableField("Positioning")
    private String positioning;

    /**
     * SELevel
     */
    @TableField("SELevel")
    @JsonProperty("sELevel")
    private String sELevel;

    /**
     * SizeGroup
     */
    @TableField("SizeGroup")
    private String sizeGroup;

    /**
     * StandardPriceCpt
     */
    @TableField("StandardPriceCpt")
    private Double standardPriceCpt;

    /**
     * StandardPrice
     */
    @TableField("StandardPrice")
    private Double standardPrice;

    /**
     * StandardPrice2
     */
    @TableField("StandardPrice2")
    private Double standardPrice2;

    /**
     * OnePrice
     */
    @TableField("OnePrice")
    private Double onePrice;

    /**
     * TagPrice
     */
    @TableField("TagPrice")
    private Double tagPrice;

    /**
     * TagPriceCpt
     */
    @TableField("TagPriceCpt")
    private Double tagPriceCpt;

    /**
     * TagPriceMax
     */
    @TableField("TagPriceMax")
    private Double tagPriceMax;

    /**
     * NewDate
     */
    @TableField("NewDate")
    private LocalDateTime newDate;

    /**
     * ProcessCost
     */
    @TableField("ProcessCost")
    private Double processCost;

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
     * DisperseQty
     */
    @TableField("DisperseQty")
    private Integer disperseQty;

    /**
     * ChangeStatus
     */
    @TableField("ChangeStatus")
    private String changeStatus;

    /**
     * DefTotal
     */
    @TableField("DefTotal")
    private Double defTotal;

    /**
     * HandTotal
     */
    @TableField("HandTotal")
    private Double handTotal;

    /**
     * Qty_XS
     */
    @TableField("Qty_XS")
    private Double qtyXS;

    /**
     * Qty_S
     */
    @TableField("Qty_S")
    private Double qtyS;

    /**
     * Qty_M
     */
    @TableField("Qty_M")
    private Double qtyM;

    /**
     * Qty_L
     */
    @TableField("Qty_L")
    private Double qtyL;

    /**
     * Qty_XL
     */
    @TableField("Qty_XL")
    private Double qtyXL;

    /**
     * Qty_XXL
     */
    @TableField("Qty_XXL")
    private Double qtyXXL;

    /**
     * Qty_XXXL
     */
    @TableField("Qty_XXXL")
    private Double qtyXXXL;

    /**
     * Qty_XXXXL
     */
    @TableField("Qty_XXXXL")
    private Double qtyXXXXL;

    /**
     * Qty_XXXXXL
     */
    @TableField("Qty_XXXXXL")
    private Double qtyXXXXXL;

    /**
     * Qty_FreeSize
     */
    @TableField("Qty_FreeSize")
    private Double qtyFreeSize;

    /**
     * TaoPer
     */
    @TableField("TaoPer")
    private Double taoPer;

    /**
     * Qty_Total
     */
    @TableField("Qty_Total")
    private Double qtyTotal;

    /**
     * SpuTotal
     */
    @TableField("SpuTotal")
    private Double spuTotal;

    /**
     * SpuCountAvg
     */
    @TableField("SpuCountAvg")
    private Double spuCountAvg;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * SaleCatagory
     */
    @TableField("SaleCatagory")
    private String saleCatagory;

    /**
     * WarehouseId
     */
    @TableField("WarehouseId")
    private String warehouseId;

    /**
     * ReqStorageDate
     */
    @TableField("ReqStorageDate")
    private LocalDateTime reqStorageDate;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * NoPriceMtr
     */
    @TableField("NoPriceMtr")
    private String noPriceMtr;

    /**
     * DataVerifyTips
     */
    @TableField("DataVerifyTips")
    private String dataVerifyTips;

    /**
     * ChangeBy
     */
    @TableField("ChangeBy")
    private String changeBy;

    /**
     * ChangeDate
     */
    @TableField("ChangeDate")
    private LocalDateTime changeDate;

}

