package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * TechAttr 实体
 * <p>
 * 对应表 <code>DS_TechAttr</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_TechAttr")
public class TechAttr extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 颜色ID。原系统技术属性唯一性为「设计 + 颜色」，
     * 同一款号的不同颜色各有一条技术属性。
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * 事业部（取自设计档案）
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * 业务实体/品牌（取自设计档案）
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * 审核状态：0=未开始 1=审批中 2=已通过 3=已驳回
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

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
     * TechSxwnCategory3
     */
    @TableField("TechSxwnCategory3")
    private String techSxwnCategory3;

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

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * MtrCatagory
     */
    @TableField("MtrCatagory")
    private String mtrCatagory;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * DevBomLineId
     */
    @TableField("DevBomLineId")
    private String devBomLineId;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

}

