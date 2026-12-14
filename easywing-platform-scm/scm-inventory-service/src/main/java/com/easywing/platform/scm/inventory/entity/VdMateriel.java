package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 供应商物料 实体
 * <p>
 * 对应表 <code>MTR_VdMateriel</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_VdMateriel")
public class VdMateriel extends ScmBaseEntity {

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * VdColorCode
     */
    @TableField("VdColorCode")
    private String vdColorCode;

    /**
     * MtrStandard
     */
    @TableField("MtrStandard")
    private String mtrStandard;

    /**
     * MtrWidth
     */
    @TableField("MtrWidth")
    private String mtrWidth;

    /**
     * VdMtrType1
     */
    @TableField("VdMtrType1")
    private String vdMtrType1;

    /**
     * GPerMeter
     */
    @TableField("GPerMeter")
    @JsonProperty("gPerMeter")
    private Double gPerMeter;

    /**
     * OrderCycle
     */
    @TableField("OrderCycle")
    private Integer orderCycle;

    /**
     * OrderMinQty
     */
    @TableField("OrderMinQty")
    private Integer orderMinQty;

    /**
     * DisperseQty
     */
    @TableField("DisperseQty")
    private Integer disperseQty;

    /**
     * CheckStatus
     */
    @TableField("CheckStatus")
    private String checkStatus;

    /**
     * CheckMultipleJudge
     */
    @TableField("CheckMultipleJudge")
    private String checkMultipleJudge;

    /**
     * CheckRemark
     */
    @TableField("CheckRemark")
    private String checkRemark;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * IsNoReqCheck
     */
    @TableField("IsNoReqCheck")
    private Boolean isNoReqCheck;

    /**
     * S_MtrCodeId
     */
    @TableField("S_MtrCodeId")
    @JsonProperty("sMtrCodeId")
    private String sMtrCodeId;

    /**
     * S_DevPrice
     */
    @TableField("S_DevPrice")
    @JsonProperty("sDevPrice")
    private Double sDevPrice;

    /**
     * MtrLossLen
     */
    @TableField("MtrLossLen")
    private Double mtrLossLen;

    /**
     * MtrErrorWt
     */
    @TableField("MtrErrorWt")
    private Double mtrErrorWt;

    /**
     * MtrPaperTubeWt
     */
    @TableField("MtrPaperTubeWt")
    private Double mtrPaperTubeWt;

    /**
     * MtrSalesPrice
     */
    @TableField("MtrSalesPrice")
    private Double mtrSalesPrice;

    /**
     * MtrNetWeight
     */
    @TableField("MtrNetWeight")
    private Double mtrNetWeight;

    /**
     * LastItemPrice
     */
    @TableField("LastItemPrice")
    private Double lastItemPrice;

    /**
     * LastItemPriceCpt
     */
    @TableField("LastItemPriceCpt")
    private Double lastItemPriceCpt;

    /**
     * LastItemPriceCptDesc
     */
    @TableField("LastItemPriceCptDesc")
    private String lastItemPriceCptDesc;

}

