package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemPoLimitRoll 实体
 * <p>
 * 对应表 <code>PLN_ItemPoLimitRoll</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_ItemPoLimitRoll")
public class ItemPoLimitRoll extends ScmBaseEntity {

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
     * PlanYear
     */
    @TableField("PlanYear")
    private Integer planYear;

    /**
     * WeekIndex
     */
    @TableField("WeekIndex")
    private Integer weekIndex;

    /**
     * PoQty
     */
    @TableField("PoQty")
    private Integer poQty;

}

