package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * ProductMtrReg 实体
 * <p>
 * 对应表 <code>PO_ProductMtrReg</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_ProductMtrReg")
public class ProductMtrReg extends ScmBaseEntity {

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * MtrType
     */
    @TableField("MtrType")
    private String mtrType;

    /**
     * MtrTypeNodigit
     */
    @TableField("MtrTypeNodigit")
    private String mtrTypeNodigit;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * PoCptCatetory
     */
    @TableField("PoCptCatetory")
    private String poCptCatetory;

    /**
     * PoTaxRate
     */
    @TableField("PoTaxRate")
    private Double poTaxRate;

    /**
     * PoQty
     */
    @TableField("PoQty")
    private BigDecimal poQty;

    /**
     * PoUnitPrice
     */
    @TableField("PoUnitPrice")
    private BigDecimal poUnitPrice;

    /**
     * PoAmt
     */
    @TableField("PoAmt")
    private BigDecimal poAmt;

    /**
     * PoStatus
     */
    @TableField("PoStatus")
    private String poStatus;

    /**
     * OrderDate
     */
    @TableField("OrderDate")
    private LocalDateTime orderDate;

    /**
     * ReturnDate
     */
    @TableField("ReturnDate")
    private LocalDateTime returnDate;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * CreateSource
     */
    @TableField("CreateSource")
    private String createSource;

    /**
     * IsCostMtr
     */
    @TableField("IsCostMtr")
    private Boolean isCostMtr;

    /**
     * IsOnlyBomMtr
     */
    @TableField("IsOnlyBomMtr")
    private Boolean isOnlyBomMtr;

    /**
     * LastUpdDate
     */
    @TableField("LastUpdDate")
    private LocalDateTime lastUpdDate;

    /**
     * CostIsUseDispersePriceCpt
     */
    @TableField("CostIsUseDispersePriceCpt")
    private Boolean costIsUseDispersePriceCpt;

    /**
     * CostUnitPrice
     */
    @TableField("CostUnitPrice")
    private Double costUnitPrice;

    /**
     * CostNewUnitPrice
     */
    @TableField("CostNewUnitPrice")
    private Double costNewUnitPrice;

    /**
     * CostDispersePrice
     */
    @TableField("CostDispersePrice")
    private Double costDispersePrice;

    /**
     * CostNewDispersePrice
     */
    @TableField("CostNewDispersePrice")
    private Double costNewDispersePrice;

    /**
     * CostUnitQty
     */
    @TableField("CostUnitQty")
    private Double costUnitQty;

    /**
     * CostNewUnitQty
     */
    @TableField("CostNewUnitQty")
    private Double costNewUnitQty;

    /**
     * CostWastage
     */
    @TableField("CostWastage")
    private Double costWastage;

}

