package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemSkcUnderLine 实体
 * <p>
 * 对应表 <code>DS_ItemSkcUnderLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemSkcUnderLine")
public class ItemSkcUnderLine extends ScmBaseEntity {

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * OrganizationId
     */
    @TableField("OrganizationId")
    private Integer organizationId;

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
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * ItemSkc
     */
    @TableField("ItemSkc")
    private String itemSkc;

}

