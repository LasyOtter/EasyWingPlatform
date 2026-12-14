package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * BaseIngredients 实体
 * <p>
 * 对应表 <code>CST_BaseIngredients</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CST_BaseIngredients")
public class BaseIngredients extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * VdCode
     */
    @TableField("VdCode")
    private String vdCode;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * ItemCategory
     */
    @TableField("ItemCategory")
    private String itemCategory;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * MinStandard
     */
    @TableField("MinStandard")
    private String minStandard;

    /**
     * BaseStandard
     */
    @TableField("BaseStandard")
    private String baseStandard;

    /**
     * MtrUnit
     */
    @TableField("MtrUnit")
    private String mtrUnit;

    /**
     * BasePrice
     */
    @TableField("BasePrice")
    private Double basePrice;

    /**
     * IncreaseInch
     */
    @TableField("IncreaseInch")
    private Double increaseInch;

    /**
     * ReducingInch
     */
    @TableField("ReducingInch")
    private Double reducingInch;

}

