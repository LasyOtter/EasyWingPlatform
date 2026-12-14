package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 物料档案 实体
 * <p>
 * 对应表 <code>MTR_Materiel</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_Materiel")
public class Materiel extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * MtrCode
     */
    @TableField("MtrCode")
    private String mtrCode;

    /**
     * MtrOldCode
     */
    @TableField("MtrOldCode")
    private String mtrOldCode;

    /**
     * MtrUnit
     */
    @TableField("MtrUnit")
    private String mtrUnit;

    /**
     * MtrStandard
     */
    @TableField("MtrStandard")
    private String mtrStandard;

    /**
     * MtrName
     */
    @TableField("MtrName")
    private String mtrName;

    /**
     * MtrType1
     */
    @TableField("MtrType1")
    private String mtrType1;

    /**
     * S_MtrType1Name
     */
    @TableField("S_MtrType1Name")
    @JsonProperty("sMtrType1Name")
    private String sMtrType1Name;

    /**
     * MtrType2
     */
    @TableField("MtrType2")
    private String mtrType2;

    /**
     * S_MtrType2Name
     */
    @TableField("S_MtrType2Name")
    @JsonProperty("sMtrType2Name")
    private String sMtrType2Name;

    /**
     * MtrType3
     */
    @TableField("MtrType3")
    private String mtrType3;

    /**
     * S_MtrType3Name
     */
    @TableField("S_MtrType3Name")
    @JsonProperty("sMtrType3Name")
    private String sMtrType3Name;

    /**
     * Developer
     */
    @TableField("Developer")
    private String developer;

    /**
     * Buyer
     */
    @TableField("Buyer")
    private String buyer;

    /**
     * GPerMeter
     */
    @TableField("GPerMeter")
    @JsonProperty("gPerMeter")
    private Double gPerMeter;

    /**
     * Year
     */
    @TableField("Year")
    private String year;

    /**
     * Season
     */
    @TableField("Season")
    private String season;

    /**
     * IsReserve
     */
    @TableField("IsReserve")
    private Boolean isReserve;

    /**
     * Warehouse
     */
    @TableField("Warehouse")
    private String warehouse;

    /**
     * MtrCodeImagePath
     */
    @TableField("MtrCodeImagePath")
    private String mtrCodeImagePath;

    /**
     * MtrWidth
     */
    @TableField("MtrWidth")
    private Double mtrWidth;

    /**
     * DefaultWastage
     */
    @TableField("DefaultWastage")
    private Double defaultWastage;

    /**
     * ShrinkLatitude
     */
    @TableField("ShrinkLatitude")
    private Double shrinkLatitude;

    /**
     * ShrinkLongitude
     */
    @TableField("ShrinkLongitude")
    private Double shrinkLongitude;

    /**
     * MtrCategory
     */
    @TableField("MtrCategory")
    private String mtrCategory;

    /**
     * ThicknessIndex
     */
    @TableField("ThicknessIndex")
    private String thicknessIndex;

    /**
     * ElasticIndex
     */
    @TableField("ElasticIndex")
    private String elasticIndex;

    /**
     * SoftIndex
     */
    @TableField("SoftIndex")
    private String softIndex;

    /**
     * TextureTouch
     */
    @TableField("TextureTouch")
    private String textureTouch;

    /**
     * MeterPerKg
     */
    @TableField("MeterPerKg")
    private Double meterPerKg;

    /**
     * Ingredient
     */
    @TableField("Ingredient")
    private String ingredient;

    /**
     * RiskAssessment
     */
    @TableField("RiskAssessment")
    private String riskAssessment;

    /**
     * MtrQualityLevel
     */
    @TableField("MtrQualityLevel")
    private String mtrQualityLevel;

    /**
     * MtrPriceLevel
     */
    @TableField("MtrPriceLevel")
    private String mtrPriceLevel;

    /**
     * MtrDeliveryTime
     */
    @TableField("MtrDeliveryTime")
    private String mtrDeliveryTime;

}

