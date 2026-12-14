package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * OutItemTechAttr 实体
 * <p>
 * 对应表 <code>DS_OutItemTechAttr</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_OutItemTechAttr")
public class OutItemTechAttr extends ScmBaseEntity {

    /**
     * BrandName
     */
    @TableField("BrandName")
    private String brandName;

    /**
     * ItemCode
     */
    @TableField("ItemCode")
    private String itemCode;

    /**
     * SizeGroup
     */
    @TableField("SizeGroup")
    private String sizeGroup;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * QcCode
     */
    @TableField("QcCode")
    private String qcCode;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * TechGPerMeter
     */
    @TableField("TechGPerMeter")
    private Double techGPerMeter;

    /**
     * TechStyle
     */
    @TableField("TechStyle")
    private String techStyle;

    /**
     * TechBWHStyle
     */
    @TableField("TechBWHStyle")
    private String techBWHStyle;

    /**
     * TechCollarStyle
     */
    @TableField("TechCollarStyle")
    private String techCollarStyle;

    /**
     * TechTechnology
     */
    @TableField("TechTechnology")
    private String techTechnology;

    /**
     * TechClothesLength
     */
    @TableField("TechClothesLength")
    private String techClothesLength;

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
     * TechQualityStandard3
     */
    @TableField("TechQualityStandard3")
    private String techQualityStandard3;

    /**
     * TechSafetyStyle
     */
    @TableField("TechSafetyStyle")
    private String techSafetyStyle;

    /**
     * TechJean
     */
    @TableField("TechJean")
    private String techJean;

    /**
     * TechQualityGrade
     */
    @TableField("TechQualityGrade")
    private String techQualityGrade;

    /**
     * TechWashCareLabel
     */
    @TableField("TechWashCareLabel")
    private String techWashCareLabel;

    /**
     * TechModelStyle
     */
    @TableField("TechModelStyle")
    private String techModelStyle;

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

    /**
     * TechBasis3
     */
    @TableField("TechBasis3")
    private String techBasis3;

    /**
     * TechBasisIsCheck
     */
    @TableField("TechBasisIsCheck")
    private Boolean techBasisIsCheck;

    /**
     * TechBasisCheckMsg
     */
    @TableField("TechBasisCheckMsg")
    private String techBasisCheckMsg;

    /**
     * TechBasisContent
     */
    @TableField("TechBasisContent")
    private String techBasisContent;

    /**
     * TechTrouserLen
     */
    @TableField("TechTrouserLen")
    private String techTrouserLen;

    /**
     * TechSkirtLen
     */
    @TableField("TechSkirtLen")
    private String techSkirtLen;

    /**
     * TechBaseSizeId
     */
    @TableField("TechBaseSizeId")
    private String techBaseSizeId;

}

