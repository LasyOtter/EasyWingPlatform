package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Ingredients 实体
 * <p>
 * 对应表 <code>CST_Ingredients</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CST_Ingredients")
public class Ingredients extends ScmBaseEntity {

    /**
     * BiId
     */
    @TableField("BiId")
    private String biId;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * MtrStandard
     */
    @TableField("MtrStandard")
    private String mtrStandard;

    /**
     * UserPart
     */
    @TableField("UserPart")
    private String userPart;

    /**
     * MtrUnit
     */
    @TableField("MtrUnit")
    private String mtrUnit;

    /**
     * UnitQty
     */
    @TableField("UnitQty")
    private Double unitQty;

    /**
     * VdCode
     */
    @TableField("VdCode")
    private String vdCode;

    /**
     * CostAmt
     */
    @TableField("CostAmt")
    private Double costAmt;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * VdColorName
     */
    @TableField("VdColorName")
    private String vdColorName;

}

