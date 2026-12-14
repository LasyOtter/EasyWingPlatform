package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * AutoStyleTypeSizePer 实体
 * <p>
 * 对应表 <code>PO_AutoStyleTypeSizePer</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_AutoStyleTypeSizePer")
public class AutoStyleTypeSizePer extends ScmBaseEntity {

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
     * ChannelCategory
     */
    @TableField("ChannelCategory")
    private String channelCategory;

    /**
     * PoColorCategory
     */
    @TableField("PoColorCategory")
    private String poColorCategory;

    /**
     * Per_XS
     */
    @TableField("Per_XS")
    private Double perXS;

    /**
     * Per_S
     */
    @TableField("Per_S")
    private Double perS;

    /**
     * Per_M
     */
    @TableField("Per_M")
    private Double perM;

    /**
     * Per_L
     */
    @TableField("Per_L")
    private Double perL;

    /**
     * Per_XL
     */
    @TableField("Per_XL")
    private Double perXL;

    /**
     * Per_XXL
     */
    @TableField("Per_XXL")
    private Double perXXL;

    /**
     * Per_XXXL
     */
    @TableField("Per_XXXL")
    private Double perXXXL;

    /**
     * Per_XXXXL
     */
    @TableField("Per_XXXXL")
    private Double perXXXXL;

    /**
     * Per_XXXXXL
     */
    @TableField("Per_XXXXXL")
    private Double perXXXXXL;

    /**
     * Per_FreeSize
     */
    @TableField("Per_FreeSize")
    private Double perFreeSize;

}

