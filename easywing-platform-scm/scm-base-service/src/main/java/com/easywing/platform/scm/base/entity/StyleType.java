package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 款式类型 实体
 * <p>
 * 对应表 <code>BASE_StyleType</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_StyleType")
public class StyleType extends ScmBaseEntity {

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * EnName
     */
    @TableField("EnName")
    private String enName;

    /**
     * ParentId
     */
    @TableField("ParentId")
    private String parentId;

    /**
     * MtrSizeMaterielId
     */
    @TableField("MtrSizeMaterielId")
    private String mtrSizeMaterielId;

    /**
     * MtrSizeMaterielId2
     */
    @TableField("MtrSizeMaterielId2")
    private String mtrSizeMaterielId2;

    /**
     * MtrPackAccessoryId
     */
    @TableField("MtrPackAccessoryId")
    private String mtrPackAccessoryId;

    /**
     * BaseSizeId
     */
    @TableField("BaseSizeId")
    private String baseSizeId;

    /**
     * DsMfgTplId
     */
    @TableField("DsMfgTplId")
    private String dsMfgTplId;

    /**
     * Code
     */
    @TableField("Code")
    private String code;

    /**
     * StyleCategory
     */
    @TableField("StyleCategory")
    private String styleCategory;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * 层级：1/2/3，对应设计档案 StyleType1/2/3
     */
    @TableField("LevelNum")
    private Integer levelNum;

    /**
     * VipSizeTplName
     */
    @TableField("VipSizeTplName")
    private String vipSizeTplName;

    /**
     * SizeTplToPicName
     */
    @TableField("SizeTplToPicName")
    private String sizeTplToPicName;

    /**
     * VipStyle2Name
     */
    @TableField("VipStyle2Name")
    private String vipStyle2Name;

    /**
     * VipStyle2Code
     */
    @TableField("VipStyle2Code")
    private String vipStyle2Code;

    /**
     * VipStyle3Name
     */
    @TableField("VipStyle3Name")
    private String vipStyle3Name;

    /**
     * VipStyle3Code
     */
    @TableField("VipStyle3Code")
    private String vipStyle3Code;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * TagPriceMax
     */
    @TableField("TagPriceMax")
    private Double tagPriceMax;

    /**
     * DefDsSleeveLength
     */
    @TableField("DefDsSleeveLength")
    private String defDsSleeveLength;

}

