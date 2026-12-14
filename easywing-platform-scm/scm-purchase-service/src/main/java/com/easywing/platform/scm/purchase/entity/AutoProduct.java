package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * AutoProduct 实体
 * <p>
 * 对应表 <code>PO_AutoProduct</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_AutoProduct")
public class AutoProduct extends ScmBaseEntity {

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
     * SizeGroup
     */
    @TableField("SizeGroup")
    private String sizeGroup;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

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
     * TaoPer
     */
    @TableField("TaoPer")
    private Double taoPer;

    /**
     * ReqStorageDate
     */
    @TableField("ReqStorageDate")
    private LocalDateTime reqStorageDate;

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
     * Qty_Total
     */
    @TableField("Qty_Total")
    private Double qtyTotal;

}

