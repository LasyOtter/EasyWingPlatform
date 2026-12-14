package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemPartData 实体
 * <p>
 * 对应表 <code>EXT_ItemPartData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemPartData")
public class ItemPartData extends ScmBaseEntity {

    /**
     * PartName
     */
    @TableField("PartName")
    private String partName;

    /**
     * PartCode
     */
    @TableField("PartCode")
    private String partCode;

    /**
     * PartDesc
     */
    @TableField("PartDesc")
    private String partDesc;

}

