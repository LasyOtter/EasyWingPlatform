package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemTailorTech 实体
 * <p>
 * 对应表 <code>EXT_ItemTailorTech</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemTailorTech")
public class ItemTailorTech extends ScmBaseEntity {

    /**
     * TechName
     */
    @TableField("TechName")
    private String techName;

    /**
     * Complexity
     */
    @TableField("Complexity")
    private String complexity;

}

