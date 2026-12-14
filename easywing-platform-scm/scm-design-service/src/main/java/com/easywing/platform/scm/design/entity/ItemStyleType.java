package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemStyleType 实体
 * <p>
 * 对应表 <code>EXT_ItemStyleType</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemStyleType")
public class ItemStyleType extends ScmBaseEntity {

    /**
     * MtrName
     */
    @TableField("MtrName")
    private String mtrName;

    /**
     * StyleName1
     */
    @TableField("StyleName1")
    private String styleName1;

    /**
     * StyleName2
     */
    @TableField("StyleName2")
    private String styleName2;

    /**
     * StyleName3
     */
    @TableField("StyleName3")
    private String styleName3;

}

