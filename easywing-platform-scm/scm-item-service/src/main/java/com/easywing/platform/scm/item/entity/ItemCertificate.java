package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemCertificate 实体
 * <p>
 * 对应表 <code>DS_ItemCertificate</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemCertificate")
public class ItemCertificate extends ScmBaseEntity {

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
     * ItemSkc
     */
    @TableField("ItemSkc")
    private String itemSkc;

    /**
     * ItemSku
     */
    @TableField("ItemSku")
    private String itemSku;

    /**
     * SizeCode
     */
    @TableField("SizeCode")
    private String sizeCode;

    /**
     * SizeName
     */
    @TableField("SizeName")
    private String sizeName;

}

