package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ItemPoVd 实体
 * <p>
 * 对应表 <code>PLN_ItemPoVd</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_ItemPoVd")
public class ItemPoVd extends ScmBaseEntity {

    /**
     * 品牌名称（原 ResultColumn，产能监控按品牌筛选的冗余列）
     */
    @TableField("BrandName")
    private String brandName;

    /**
     * 供应商ID（原 PLN_ItemPoVd.VdId；新库建表时遗漏，导致产能监控月产能无归属）
     */
    @TableField("VdId")
    private String vdId;

    /**
     * 工厂简称（原 ResultColumn 冗余列）
     */
    @TableField("VdShortName")
    private String vdShortName;

    /**
     * PlanDate
     */
    @TableField("PlanDate")
    private LocalDateTime planDate;

    /**
     * PlanQty
     */
    @TableField("PlanQty")
    private Integer planQty;

    /**
     * MthCapacityQty
     */
    @TableField("MthCapacityQty")
    private Integer mthCapacityQty;

}

