package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * SizeMateriel 实体
 * <p>
 * 对应表 <code>MTR_SizeMateriel</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_SizeMateriel")
public class SizeMateriel extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * MtrItem
     */
    @TableField("MtrItem")
    private String mtrItem;

    /**
     * MtrUnit
     */
    @TableField("MtrUnit")
    private String mtrUnit;

    /**
     * XS_MtrCodeId
     */
    @TableField("XS_MtrCodeId")
    @JsonProperty("xSMtrCodeId")
    private String xSMtrCodeId;

    /**
     * S_MtrCodeId
     */
    @TableField("S_MtrCodeId")
    @JsonProperty("sMtrCodeId")
    private String sMtrCodeId;

    /**
     * M_MtrCodeId
     */
    @TableField("M_MtrCodeId")
    @JsonProperty("mMtrCodeId")
    private String mMtrCodeId;

    /**
     * L_MtrCodeId
     */
    @TableField("L_MtrCodeId")
    @JsonProperty("lMtrCodeId")
    private String lMtrCodeId;

    /**
     * XL_MtrCodeId
     */
    @TableField("XL_MtrCodeId")
    @JsonProperty("xLMtrCodeId")
    private String xLMtrCodeId;

    /**
     * XXL_MtrCodeId
     */
    @TableField("XXL_MtrCodeId")
    @JsonProperty("xXLMtrCodeId")
    private String xXLMtrCodeId;

    /**
     * XXXL_MtrCodeId
     */
    @TableField("XXXL_MtrCodeId")
    @JsonProperty("xXXLMtrCodeId")
    private String xXXLMtrCodeId;

    /**
     * XXXXL_MtrCodeId
     */
    @TableField("XXXXL_MtrCodeId")
    @JsonProperty("xXXXLMtrCodeId")
    private String xXXXLMtrCodeId;

    /**
     * XXXXXL_MtrCodeId
     */
    @TableField("XXXXXL_MtrCodeId")
    @JsonProperty("xXXXXLMtrCodeId")
    private String xXXXXLMtrCodeId;

    /**
     * FreeSize_MtrCodeId
     */
    @TableField("FreeSize_MtrCodeId")
    private String freeSizeMtrCodeId;

    /**
     * UsePart
     */
    @TableField("UsePart")
    private String usePart;

    /**
     * Wastage
     */
    @TableField("Wastage")
    private Double wastage;

}

