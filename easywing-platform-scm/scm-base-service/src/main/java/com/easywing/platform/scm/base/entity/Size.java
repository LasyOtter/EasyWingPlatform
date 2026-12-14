package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.io.Serial;
import java.io.Serializable;

/**
 * 尺码字典 实体
 * <p>
 * 对应表 <code>BASE_Size</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("BASE_Size")
public class Size implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * SizeCode
     */
    @TableField("SizeCode")
    private String sizeCode;

    /**
     * SizeName
     */
    @TableField("SizeName")
    private String sizeName;

    /**
     * XS_Size
     */
    @TableField("XS_Size")
    @JsonProperty("xSSize")
    private String xSSize;

    /**
     * XS_ModelNum
     */
    @TableField("XS_ModelNum")
    @JsonProperty("xSModelNum")
    private String xSModelNum;

    /**
     * XS_Code
     */
    @TableField("XS_Code")
    @JsonProperty("xSCode")
    private String xSCode;

    /**
     * S_Size
     */
    @TableField("S_Size")
    @JsonProperty("sSize")
    private String sSize;

    /**
     * S_ModelNum
     */
    @TableField("S_ModelNum")
    @JsonProperty("sModelNum")
    private String sModelNum;

    /**
     * S_Code
     */
    @TableField("S_Code")
    @JsonProperty("sCode")
    private String sCode;

    /**
     * L_Size
     */
    @TableField("L_Size")
    @JsonProperty("lSize")
    private String lSize;

    /**
     * L_ModelNum
     */
    @TableField("L_ModelNum")
    @JsonProperty("lModelNum")
    private String lModelNum;

    /**
     * L_Code
     */
    @TableField("L_Code")
    @JsonProperty("lCode")
    private String lCode;

    /**
     * M_Size
     */
    @TableField("M_Size")
    @JsonProperty("mSize")
    private String mSize;

    /**
     * M_ModelNum
     */
    @TableField("M_ModelNum")
    @JsonProperty("mModelNum")
    private String mModelNum;

    /**
     * M_Code
     */
    @TableField("M_Code")
    @JsonProperty("mCode")
    private String mCode;

    /**
     * XL_Size
     */
    @TableField("XL_Size")
    @JsonProperty("xLSize")
    private String xLSize;

    /**
     * XL_ModelNum
     */
    @TableField("XL_ModelNum")
    @JsonProperty("xLModelNum")
    private String xLModelNum;

    /**
     * XL_Code
     */
    @TableField("XL_Code")
    @JsonProperty("xLCode")
    private String xLCode;

    /**
     * XXL_Size
     */
    @TableField("XXL_Size")
    @JsonProperty("xXLSize")
    private String xXLSize;

    /**
     * XXL_ModelNum
     */
    @TableField("XXL_ModelNum")
    @JsonProperty("xXLModelNum")
    private String xXLModelNum;

    /**
     * XXL_Code
     */
    @TableField("XXL_Code")
    @JsonProperty("xXLCode")
    private String xXLCode;

    /**
     * XXXL_Size
     */
    @TableField("XXXL_Size")
    @JsonProperty("xXXLSize")
    private String xXXLSize;

    /**
     * XXXL_ModelNum
     */
    @TableField("XXXL_ModelNum")
    @JsonProperty("xXXLModelNum")
    private String xXXLModelNum;

    /**
     * XXXL_Code
     */
    @TableField("XXXL_Code")
    @JsonProperty("xXXLCode")
    private String xXXLCode;

    /**
     * XXXXL_Size
     */
    @TableField("XXXXL_Size")
    @JsonProperty("xXXXLSize")
    private String xXXXLSize;

    /**
     * XXXXL_ModelNum
     */
    @TableField("XXXXL_ModelNum")
    @JsonProperty("xXXXLModelNum")
    private String xXXXLModelNum;

    /**
     * XXXXL_Code
     */
    @TableField("XXXXL_Code")
    @JsonProperty("xXXXLCode")
    private String xXXXLCode;

    /**
     * XXXXXL_Size
     */
    @TableField("XXXXXL_Size")
    @JsonProperty("xXXXXLSize")
    private String xXXXXLSize;

    /**
     * XXXXXL_ModelNum
     */
    @TableField("XXXXXL_ModelNum")
    @JsonProperty("xXXXXLModelNum")
    private String xXXXXLModelNum;

    /**
     * XXXXXL_Code
     */
    @TableField("XXXXXL_Code")
    @JsonProperty("xXXXXLCode")
    private String xXXXXLCode;

    /**
     * F_Size
     */
    @TableField("F_Size")
    @JsonProperty("fSize")
    private String fSize;

    /**
     * F_ModelNum
     */
    @TableField("F_ModelNum")
    @JsonProperty("fModelNum")
    private String fModelNum;

    /**
     * F_Code
     */
    @TableField("F_Code")
    @JsonProperty("fCode")
    private String fCode;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

    /**
     * ModifyBy
     */
    @TableField("ModifyBy")
    private String modifyBy;

    /**
     * ModifyDate
     */
    @TableField("ModifyDate")
    private LocalDateTime modifyDate;

}

