package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * OPMYearSeasonPlanInc 实体
 * <p>
 * 对应表 <code>BI_OPM_YearSeasonPlan_Inc</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BI_OPM_YearSeasonPlan_Inc")
public class OPMYearSeasonPlanInc extends ScmBaseEntity {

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
     * SpringInc
     */
    @TableField("SpringInc")
    private Integer springInc;

    /**
     * SummerInc
     */
    @TableField("SummerInc")
    private Integer summerInc;

    /**
     * AutumnInc
     */
    @TableField("AutumnInc")
    private Integer autumnInc;

    /**
     * WinterInc
     */
    @TableField("WinterInc")
    private Integer winterInc;

}

