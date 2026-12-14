package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 计划款式 实体
 * <p>
 * 对应表 <code>PLN_Style</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_Style")
public class Style extends ScmBaseEntity {

    /**
     * PlanSource
     */
    @TableField("PlanSource")
    private String planSource;

    /**
     * PlanYear
     */
    @TableField("PlanYear")
    private Integer planYear;

    /**
     * PlanSeason
     */
    @TableField("PlanSeason")
    private String planSeason;

    /**
     * Band
     */
    @TableField("Band")
    @JsonProperty("band")
    private String bandName;

    /**
     * BandId
     */
    @TableField("BandId")
    private String bandId;

    /**
     * Platform
     */
    @TableField("Platform")
    private String platform;

    /**
     * Positioning
     */
    @TableField("Positioning")
    private String positioning;

    /**
     * Frequency
     */
    @TableField("Frequency")
    private String frequency;

    /**
     * ApplySex
     */
    @TableField("ApplySex")
    private String applySex;

    /**
     * StyleType1
     */
    @TableField("StyleType1")
    private String styleType1;

    /**
     * CostLowerLimit
     */
    @TableField("CostLowerLimit")
    private Double costLowerLimit;

    /**
     * CostStandardPrice
     */
    @TableField("CostStandardPrice")
    private Double costStandardPrice;

    /**
     * CostUpperLimit
     */
    @TableField("CostUpperLimit")
    private Double costUpperLimit;

    /**
     * PlanNewUpperLimit
     */
    @TableField("PlanNewUpperLimit")
    private Double planNewUpperLimit;

    /**
     * PlanNewLowerLimit
     */
    @TableField("PlanNewLowerLimit")
    private Double planNewLowerLimit;

    /**
     * PlanQty
     */
    @TableField("PlanQty")
    private Integer planQty;

    /**
     * PlanDevQty
     */
    @TableField("PlanDevQty")
    private Integer planDevQty;

    /**
     * SELevel
     */
    @TableField("SELevel")
    @JsonProperty("sELevel")
    private String sELevel;

    /**
     * OutUpperLimit
     */
    @TableField("OutUpperLimit")
    private String outUpperLimit;

    /**
     * OutputVal
     */
    @TableField("OutputVal")
    private Double outputVal;

    /**
     * OutLowerLimit
     */
    @TableField("OutLowerLimit")
    private String outLowerLimit;

    /**
     * OutputNum
     */
    @TableField("OutputNum")
    private Double outputNum;

    /**
     * PlnNewPrice
     */
    @TableField("PlnNewPrice")
    private Double plnNewPrice;

}

