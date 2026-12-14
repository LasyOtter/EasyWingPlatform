package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * WzDevProcess 实体
 * <p>
 * 对应表 <code>WARN_WzDevProcess</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_WzDevProcess")
public class WzDevProcess extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * SupplierName
     */
    @TableField("SupplierName")
    private String supplierName;

    /**
     * SupplierItemCode
     */
    @TableField("SupplierItemCode")
    private String supplierItemCode;

    /**
     * ItemDesc
     */
    @TableField("ItemDesc")
    private String itemDesc;

    /**
     * SizeAndQtyInfo
     */
    @TableField("SizeAndQtyInfo")
    private String sizeAndQtyInfo;

    /**
     * PoUnitPrice
     */
    @TableField("PoUnitPrice")
    private Double poUnitPrice;

    /**
     * WzStandardPrice
     */
    @TableField("WzStandardPrice")
    private Double wzStandardPrice;

    /**
     * DrawPicDate
     */
    @TableField("DrawPicDate")
    private LocalDateTime drawPicDate;

    /**
     * TakePicDate
     */
    @TableField("TakePicDate")
    private LocalDateTime takePicDate;

    /**
     * ReTakePicDate
     */
    @TableField("ReTakePicDate")
    private LocalDateTime reTakePicDate;

    /**
     * ToNewDate
     */
    @TableField("ToNewDate")
    private LocalDateTime toNewDate;

    /**
     * ItemTitle
     */
    @TableField("ItemTitle")
    private String itemTitle;

    /**
     * ItemSellingPoint
     */
    @TableField("ItemSellingPoint")
    private String itemSellingPoint;

    /**
     * FabricNarrate
     */
    @TableField("FabricNarrate")
    private String fabricNarrate;

    /**
     * MainItemInfo
     */
    @TableField("MainItemInfo")
    private String mainItemInfo;

    /**
     * Remark1
     */
    @TableField("Remark1")
    private String remark1;

    /**
     * Remark2
     */
    @TableField("Remark2")
    private String remark2;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

}

