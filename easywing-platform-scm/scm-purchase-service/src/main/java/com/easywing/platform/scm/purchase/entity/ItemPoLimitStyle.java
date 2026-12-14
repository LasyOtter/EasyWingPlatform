package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemPoLimitStyle 实体
 * <p>
 * 对应表 <code>PLN_ItemPoLimitStyle</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_ItemPoLimitStyle")
public class ItemPoLimitStyle extends ScmBaseEntity {

    /**
     * PlanYear
     */
    @TableField("PlanYear")
    private Integer planYear;

    /**
     * OrderCategory
     */
    @TableField("OrderCategory")
    private String orderCategory;

    /**
     * StyleType
     */
    @TableField("StyleType")
    private String styleType;

    /**
     * Mth1
     */
    @TableField("Mth1")
    private Integer mth1;

    /**
     * Mth2
     */
    @TableField("Mth2")
    private Integer mth2;

    /**
     * Mth3
     */
    @TableField("Mth3")
    private Integer mth3;

    /**
     * Mth4
     */
    @TableField("Mth4")
    private Integer mth4;

    /**
     * Mth5
     */
    @TableField("Mth5")
    private Integer mth5;

    /**
     * Mth6
     */
    @TableField("Mth6")
    private Integer mth6;

    /**
     * Mth7
     */
    @TableField("Mth7")
    private Integer mth7;

    /**
     * Mth8
     */
    @TableField("Mth8")
    private Integer mth8;

    /**
     * Mth9
     */
    @TableField("Mth9")
    private Integer mth9;

    /**
     * Mth10
     */
    @TableField("Mth10")
    private Integer mth10;

    /**
     * Mth11
     */
    @TableField("Mth11")
    private Integer mth11;

    /**
     * Mth12
     */
    @TableField("Mth12")
    private Integer mth12;

}

