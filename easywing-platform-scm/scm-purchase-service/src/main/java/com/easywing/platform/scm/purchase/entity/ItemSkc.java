package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ItemSkc 实体
 * <p>
 * 对应表 <code>PO_ItemSkc</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_ItemSkc")
public class ItemSkc extends ScmBaseEntity {

    /**
     * OrderStatus
     */
    @TableField("OrderStatus")
    private Integer orderStatus;

    /**
     * ItemSkcId
     */
    @TableField("ItemSkcId")
    private String itemSkcId;

    /**
     * OrderCategory
     */
    @TableField("OrderCategory")
    private String orderCategory;

    /**
     * SaleCatagory
     */
    @TableField("SaleCatagory")
    private String saleCatagory;

    /**
     * NewDate
     */
    @TableField("NewDate")
    private LocalDateTime newDate;

    /**
     * ReqStorageDate
     */
    @TableField("ReqStorageDate")
    private LocalDateTime reqStorageDate;

    /**
     * Warehouse
     */
    @TableField("Warehouse")
    private String warehouse;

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
     * Qty_FreeSize
     */
    @TableField("Qty_FreeSize")
    private Double qtyFreeSize;

    /**
     * Qty_Total
     */
    @TableField("Qty_Total")
    private Double qtyTotal;

    /**
     * TaoPer
     */
    @TableField("TaoPer")
    private Double taoPer;

}

