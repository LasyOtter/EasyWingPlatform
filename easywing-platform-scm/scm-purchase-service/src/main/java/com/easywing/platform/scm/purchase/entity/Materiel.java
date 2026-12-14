package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Materiel 实体
 * <p>
 * 对应表 <code>PLN_Materiel</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_Materiel")
public class Materiel extends ScmBaseEntity {

    /**
     * ApplyStyleType
     */
    @TableField("ApplyStyleType")
    private String applyStyleType;

    /**
     * ApplyYear
     */
    @TableField("ApplyYear")
    private Integer applyYear;

    /**
     * ApplySeason
     */
    @TableField("ApplySeason")
    private String applySeason;

    /**
     * Price
     */
    @TableField("Price")
    private Double price;

    /**
     * StyleQty
     */
    @TableField("StyleQty")
    private Integer styleQty;

}

