package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DesignMfgSizeLine 实体
 * <p>
 * 对应表 <code>DS_DesignMfgSizeLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignMfgSizeLine")
public class DesignMfgSizeLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MeasurePart
     */
    @TableField("MeasurePart")
    private String measurePart;

    /**
     * MeasureMethod
     */
    @TableField("MeasureMethod")
    private String measureMethod;

    /**
     * XS_Value
     */
    @TableField("XS_Value")
    @JsonProperty("xSValue")
    private Double xSValue;

    /**
     * S_Value
     */
    @TableField("S_Value")
    @JsonProperty("sValue")
    private Double sValue;

    /**
     * M_Value
     */
    @TableField("M_Value")
    @JsonProperty("mValue")
    private Double mValue;

    /**
     * L_Value
     */
    @TableField("L_Value")
    @JsonProperty("lValue")
    private Double lValue;

    /**
     * XL_Value
     */
    @TableField("XL_Value")
    @JsonProperty("xLValue")
    private Double xLValue;

    /**
     * XXL_Value
     */
    @TableField("XXL_Value")
    @JsonProperty("xXLValue")
    private Double xXLValue;

    /**
     * XXXL_Value
     */
    @TableField("XXXL_Value")
    @JsonProperty("xXXLValue")
    private Double xXXLValue;

    /**
     * XXXXL_Value
     */
    @TableField("XXXXL_Value")
    @JsonProperty("xXXXLValue")
    private Double xXXXLValue;

    /**
     * XXXXXL_Value
     */
    @TableField("XXXXXL_Value")
    @JsonProperty("xXXXXLValue")
    private Double xXXXXLValue;

    /**
     * F_Value
     */
    @TableField("F_Value")
    @JsonProperty("fValue")
    private Double fValue;

    /**
     * ErrorValue
     */
    @TableField("ErrorValue")
    private Double errorValue;

    /**
     * StepValue
     */
    @TableField("StepValue")
    private Double stepValue;

    /**
     * StepValue2
     */
    @TableField("StepValue2")
    private Double stepValue2;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

}

