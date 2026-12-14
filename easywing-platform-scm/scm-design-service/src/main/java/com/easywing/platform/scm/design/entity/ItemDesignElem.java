package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemDesignElem 实体
 * <p>
 * 对应表 <code>EXT_ItemDesignElem</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemDesignElem")
public class ItemDesignElem extends ScmBaseEntity {

    /**
     * ElemName
     */
    @TableField("ElemName")
    private String elemName;

    /**
     * ElemCategory
     */
    @TableField("ElemCategory")
    private String elemCategory;

}

