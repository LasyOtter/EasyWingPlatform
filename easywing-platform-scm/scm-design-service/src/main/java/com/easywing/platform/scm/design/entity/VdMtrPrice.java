package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商价格 实体
 * <p>
 * 对应表 <code>CST_VdMtrPrice</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CST_VdMtrPrice")
public class VdMtrPrice extends ScmBaseEntity {

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * ItemPrice
     */
    @TableField("ItemPrice")
    private Double itemPrice;

    /**
     * TaxPoint
     */
    @TableField("TaxPoint")
    private Double taxPoint;

    /**
     * StartDate
     */
    @TableField("StartDate")
    private LocalDateTime startDate;

    /**
     * EndDate
     */
    @TableField("EndDate")
    private LocalDateTime endDate;

    /**
     * OldStartDate
     */
    @TableField("OldStartDate")
    private LocalDateTime oldStartDate;

    /**
     * OldEndDate
     */
    @TableField("OldEndDate")
    private LocalDateTime oldEndDate;

    /**
     * MtrCardRemark
     */
    @TableField("MtrCardRemark")
    private String mtrCardRemark;

    /**
     * ItemPriceCpt
     */
    @TableField("ItemPriceCpt")
    private Double itemPriceCpt;

    /**
     * ItemPriceCptDesc
     */
    @TableField("ItemPriceCptDesc")
    private String itemPriceCptDesc;

    /**
     * IsCptItemPrice
     */
    @TableField("IsCptItemPrice")
    private Boolean isCptItemPrice;

}

