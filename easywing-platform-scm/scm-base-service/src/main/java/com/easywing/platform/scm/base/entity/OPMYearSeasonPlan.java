package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * OPMYearSeasonPlan 实体
 * <p>
 * 对应表 <code>BI_OPM_YearSeasonPlan</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BI_OPM_YearSeasonPlan")
public class OPMYearSeasonPlan extends ScmIntIdEntity {

    /**
     * BrandName
     */
    @TableField("BrandName")
    private String brandName;

    /**
     * PlanMth
     */
    @TableField("PlanMth")
    private LocalDateTime planMth;

    /**
     * Season
     */
    @TableField("Season")
    private String season;

    /**
     * SaleQty
     */
    @TableField("SaleQty")
    private Integer saleQty;

    /**
     * PoQty
     */
    @TableField("PoQty")
    private Integer poQty;

    /**
     * PoQtyOfSD
     */
    @TableField("PoQtyOfSD")
    private Integer poQtyOfSD;

    /**
     * PoQtyOfFD
     */
    @TableField("PoQtyOfFD")
    private Integer poQtyOfFD;

    /**
     * StorageQty
     */
    @TableField("StorageQty")
    private Integer storageQty;

    /**
     * TraQty
     */
    @TableField("TraQty")
    private Integer traQty;

    /**
     * InvQty
     */
    @TableField("InvQty")
    private Integer invQty;

    /**
     * RetInWhQty
     */
    @TableField("RetInWhQty")
    private Integer retInWhQty;

    /**
     * RetInWhRealQty
     */
    @TableField("RetInWhRealQty")
    private Integer retInWhRealQty;

    /**
     * CptDate
     */
    @TableField("CptDate")
    private LocalDateTime cptDate;

    /**
     * PoQtyOfInc
     */
    @TableField("PoQtyOfInc")
    private Integer poQtyOfInc;

}

