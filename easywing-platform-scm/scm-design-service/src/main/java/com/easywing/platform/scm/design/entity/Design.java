package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设计管理 实体
 * <p>
 * 对应表 <code>DS_Design</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_Design")
public class Design extends ScmBaseEntity {

    /**
     * OldDsId
     */
    @TableField("OldDsId")
    private String oldDsId;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * 设计状态（DRAFT/PUBLISHED）
     */
    @TableField("DesignStatus")
    private String designStatus;

    /**
     * PhyThicknessIndex
     */
    @TableField("PhyThicknessIndex")
    private String phyThicknessIndex;

    /**
     * PhyElasticIndex
     */
    @TableField("PhyElasticIndex")
    private String phyElasticIndex;

    /**
     * PhyTextureTouch
     */
    @TableField("PhyTextureTouch")
    private String phyTextureTouch;

    /**
     * DesignCode
     */
    @TableField("DesignCode")
    private String designCode;

    /**
     * BrandCode
     */
    @TableField("BrandCode")
    private String brandCode;

    /**
     * DesignYear
     */
    @TableField("DesignYear")
    private Integer designYear;

    /**
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * DesignSeason
     */
    @TableField("DesignSeason")
    private String designSeason;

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
     * Merchandiser
     */
    @TableField("Merchandiser")
    private String merchandiser;

    /**
     * Platform
     */
    @TableField("Platform")
    private String platform;

    /**
     * SELevel
     */
    @TableField("SELevel")
    @JsonProperty("sELevel")
    private String sELevel;

    /**
     * ProductStyle
     */
    @TableField("ProductStyle")
    private String productStyle;

    /**
     * Designer
     */
    @TableField("Designer")
    private String designer;

    /**
     * DesignerOrgId
     */
    @TableField("DesignerOrgId")
    private Integer designerOrgId;

    /**
     * DesignDate
     */
    @TableField("DesignDate")
    private LocalDateTime designDate;

    /**
     * PlanNewDate
     */
    @TableField("PlanNewDate")
    private LocalDateTime planNewDate;

    /**
     * DevCategory
     */
    @TableField("DevCategory")
    private String devCategory;

    /**
     * Positioning
     */
    @TableField("Positioning")
    private String positioning;

    /**
     * StyleType1（款式类型一级，BASE_StyleType.Id）
     */
    @TableField("StyleType1")
    private String styleType1;

    /**
     * StyleType2（款式类型二级，BASE_StyleType.Id）
     */
    @TableField("StyleType2")
    private String styleType2;

    /**
     * StyleType3（款式类型三级，BASE_StyleType.Id）
     */
    @TableField("StyleType3")
    private String styleType3;

    /**
     * ProcessCategory
     */
    @TableField("ProcessCategory")
    private String processCategory;

    /**
     * SecOperCategory
     */
    @TableField("SecOperCategory")
    private String secOperCategory;

    /**
     * SecOperCategoryFromProcessCost
     */
    @TableField("SecOperCategoryFromProcessCost")
    private String secOperCategoryFromProcessCost;

    /**
     * StyleDesc
     */
    @TableField("StyleDesc")
    private String styleDesc;

    /**
     * SellingPoint
     */
    @TableField("SellingPoint")
    private String sellingPoint;

    /**
     * SizeGroup
     */
    @TableField("SizeGroup")
    private String sizeGroup;

    /**
     * ItemNameRemark
     */
    @TableField("ItemNameRemark")
    private String itemNameRemark;

    /**
     * DsTheme
     */
    @TableField("DsTheme")
    private String dsTheme;

    /**
     * DsSeries
     */
    @TableField("DsSeries")
    private String dsSeries;

    /**
     * DsPattern
     */
    @TableField("DsPattern")
    private String dsPattern;

    /**
     * DsSleeveStyle
     */
    @TableField("DsSleeveStyle")
    private String dsSleeveStyle;

    /**
     * DsSleeveLength
     */
    @TableField("DsSleeveLength")
    private String dsSleeveLength;

    /**
     * DsGroupStyle
     */
    @TableField("DsGroupStyle")
    private String dsGroupStyle;

    /**
     * DsStyle
     */
    @TableField("DsStyle")
    private String dsStyle;

    /**
     * DsTmallStyle
     */
    @TableField("DsTmallStyle")
    private String dsTmallStyle;

    /**
     * DsVipStyle
     */
    @TableField("DsVipStyle")
    private String dsVipStyle;

    /**
     * DsPopularElement
     */
    @TableField("DsPopularElement")
    private String dsPopularElement;

    /**
     * DsSilhouetteStyle
     */
    @TableField("DsSilhouetteStyle")
    private String dsSilhouetteStyle;

    /**
     * DsProductMix
     */
    @TableField("DsProductMix")
    private String dsProductMix;

    /**
     * DsProductStyle
     */
    @TableField("DsProductStyle")
    private String dsProductStyle;

    /**
     * DsCuttingRequirement
     */
    @TableField("DsCuttingRequirement")
    private String dsCuttingRequirement;

    /**
     * DsSpecialProcess
     */
    @TableField("DsSpecialProcess")
    private String dsSpecialProcess;

    /**
     * DsRealPocket
     */
    @TableField("DsRealPocket")
    private String dsRealPocket;

    /**
     * DsUnRealPocket
     */
    @TableField("DsUnRealPocket")
    private String dsUnRealPocket;

    /**
     * DsDismountable
     */
    @TableField("DsDismountable")
    private String dsDismountable;

    /**
     * DsWoolenSpecialProcess
     */
    @TableField("DsWoolenSpecialProcess")
    private String dsWoolenSpecialProcess;

    /**
     * DsSkirtStyle
     */
    @TableField("DsSkirtStyle")
    private String dsSkirtStyle;

    /**
     * DsPantsStyle
     */
    @TableField("DsPantsStyle")
    private String dsPantsStyle;

    /**
     * DsElement
     */
    @TableField("DsElement")
    private String dsElement;

    /**
     * DsDNA
     */
    @TableField("DsDNA")
    private String dsDNA;

    /**
     * DsSuitPeople
     */
    @TableField("DsSuitPeople")
    private String dsSuitPeople;

    /**
     * DsWaistStyle
     */
    @TableField("DsWaistStyle")
    private String dsWaistStyle;

    /**
     * DsShoulderStyle
     */
    @TableField("DsShoulderStyle")
    private String dsShoulderStyle;

    /**
     * DsTopFly
     */
    @TableField("DsTopFly")
    private String dsTopFly;

    /**
     * DsFrontFly
     */
    @TableField("DsFrontFly")
    private String dsFrontFly;

    /**
     * DsModel
     */
    @TableField("DsModel")
    private String dsModel;

    /**
     * DsWoolSize
     */
    @TableField("DsWoolSize")
    private String dsWoolSize;

    /**
     * DsLayoutScore
     */
    @TableField("DsLayoutScore")
    private Double dsLayoutScore;

    /**
     * DsTargetCost
     */
    @TableField("DsTargetCost")
    private Double dsTargetCost;

    /**
     * DsSex
     */
    @TableField("DsSex")
    private String dsSex;

    /**
     * DsDress
     */
    @TableField("DsDress")
    private String dsDress;

    /**
     * DsFun
     */
    @TableField("DsFun")
    private String dsFun;

    /**
     * DsLining
     */
    @TableField("DsLining")
    private String dsLining;

    /**
     * DsLiner
     */
    @TableField("DsLiner")
    private String dsLiner;

    /**
     * DsSuitOcc
     */
    @TableField("DsSuitOcc")
    private String dsSuitOcc;

    /**
     * DsSuitSeason
     */
    @TableField("DsSuitSeason")
    private String dsSuitSeason;

    /**
     * DsSuitAge
     */
    @TableField("DsSuitAge")
    private String dsSuitAge;

    /**
     * DsPatternCulture
     */
    @TableField("DsPatternCulture")
    private String dsPatternCulture;

    /**
     * DsRemark
     */
    @TableField("DsRemark")
    private String dsRemark;

    /**
     * WxDsZBKS
     */
    @TableField("WxDsZBKS")
    private String wxDsZBKS;

    /**
     * WxDsDKPS
     */
    @TableField("WxDsDKPS")
    private String wxDsDKPS;

    /**
     * WxDsZBHD
     */
    @TableField("WxDsZBHD")
    private String wxDsZBHD;

    /**
     * WxDsCP
     */
    @TableField("WxDsCP")
    private String wxDsCP;

    /**
     * WxDsYWGQ
     */
    @TableField("WxDsYWGQ")
    private String wxDsYWGQ;

    /**
     * WxDsWXKS
     */
    @TableField("WxDsWXKS")
    private String wxDsWXKS;

    /**
     * WxDsJDYS
     */
    @TableField("WxDsJDYS")
    private String wxDsJDYS;

    /**
     * WxDsGN
     */
    @TableField("WxDsGN")
    private String wxDsGN;

    /**
     * DsCompleteUser
     */
    @TableField("DsCompleteUser")
    private String dsCompleteUser;

    /**
     * DsCompleteDate
     */
    @TableField("DsCompleteDate")
    private LocalDateTime dsCompleteDate;

    /**
     * SampleCategory
     */
    @TableField("SampleCategory")
    private String sampleCategory;

    /**
     * DesignImagePath
     */
    @TableField("DesignImagePath")
    private String designImagePath;

    /**
     * MtrSeri
     */
    @TableField("MtrSeri")
    private String mtrSeri;

    /**
     * MtrShow
     */
    @TableField("MtrShow")
    private String mtrShow;

    /**
     * DesignCodeNew
     */
    @TableField("DesignCodeNew")
    private String designCodeNew;

    /**
     * TechBaseSizeName
     */
    @TableField("TechBaseSizeName")
    private String techBaseSizeName;

}

