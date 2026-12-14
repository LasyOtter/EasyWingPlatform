package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemSecTech 实体
 * <p>
 * 对应表 <code>EXT_ItemSecTech</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemSecTech")
public class ItemSecTech extends ScmBaseEntity {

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

