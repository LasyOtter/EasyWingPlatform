package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * OutsideItem 实体
 * <p>
 * 对应表 <code>DS_OutsideItem</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_OutsideItem")
public class OutsideItem extends ScmBaseEntity {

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
     * DesignCode
     */
    @TableField("DesignCode")
    private String designCode;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * BrandName
     */
    @TableField("BrandName")
    private String brandName;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * ColorName
     */
    @TableField("ColorName")
    private String colorName;

    /**
     * ItemSkc
     */
    @TableField("ItemSkc")
    private String itemSkc;

    /**
     * DesignYear
     */
    @TableField("DesignYear")
    private Integer designYear;

    /**
     * DesignSeason
     */
    @TableField("DesignSeason")
    private String designSeason;

    /**
     * StyleType1
     */
    @TableField("StyleType1")
    private String styleType1;

    /**
     * StyleType2
     */
    @TableField("StyleType2")
    private String styleType2;

    /**
     * StyleType3
     */
    @TableField("StyleType3")
    private String styleType3;

    /**
     * StyleType1Name
     */
    @TableField("StyleType1Name")
    private String styleType1Name;

    /**
     * StyleType2Name
     */
    @TableField("StyleType2Name")
    private String styleType2Name;

    /**
     * StyleType3Name
     */
    @TableField("StyleType3Name")
    private String styleType3Name;

    /**
     * ProcessCategory
     */
    @TableField("ProcessCategory")
    private String processCategory;

    /**
     * DevCategory
     */
    @TableField("DevCategory")
    private String devCategory;

    /**
     * DsRemark
     */
    @TableField("DsRemark")
    private String dsRemark;

    /**
     * Platform
     */
    @TableField("Platform")
    private String platform;

    /**
     * StandardPrice
     */
    @TableField("StandardPrice")
    private Double standardPrice;

    /**
     * TagPrice
     */
    @TableField("TagPrice")
    private Double tagPrice;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * VdShortName
     */
    @TableField("VdShortName")
    private String vdShortName;

    /**
     * TechQualityGrade
     */
    @TableField("TechQualityGrade")
    private String techQualityGrade;

    /**
     * TechSafetyStyle
     */
    @TableField("TechSafetyStyle")
    private String techSafetyStyle;

    /**
     * TechWashCareLabel
     */
    @TableField("TechWashCareLabel")
    private String techWashCareLabel;

    /**
     * TechBaseSizeId
     */
    @TableField("TechBaseSizeId")
    private String techBaseSizeId;

    /**
     * TechBaseSizeName
     */
    @TableField("TechBaseSizeName")
    private String techBaseSizeName;

    /**
     * TechQualityStandard
     */
    @TableField("TechQualityStandard")
    private String techQualityStandard;

    /**
     * TechQualityStandard2
     */
    @TableField("TechQualityStandard2")
    private String techQualityStandard2;

    /**
     * TechSxwnCategory
     */
    @TableField("TechSxwnCategory")
    private String techSxwnCategory;

    /**
     * TechSxwnCategory2
     */
    @TableField("TechSxwnCategory2")
    private String techSxwnCategory2;

    /**
     * TechBasis
     */
    @TableField("TechBasis")
    private String techBasis;

    /**
     * TechBasis2
     */
    @TableField("TechBasis2")
    private String techBasis2;

}

