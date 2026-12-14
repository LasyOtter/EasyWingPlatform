package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * IngredientsVdColor 实体
 * <p>
 * 对应表 <code>CST_IngredientsVdColor</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CST_IngredientsVdColor")
public class IngredientsVdColor extends ScmBaseEntity {

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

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

