package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemStyleTypeData 实体
 * <p>
 * 对应表 <code>EXT_ItemStyleTypeData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemStyleTypeData")
public class ItemStyleTypeData extends ScmBaseEntity {

    /**
     * StyleType
     */
    @TableField("StyleType")
    private String styleType;

    /**
     * StyleTypeDesc
     */
    @TableField("StyleTypeDesc")
    private String styleTypeDesc;

}

