package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Band 实体
 * <p>
 * 对应表 <code>PLN_Band</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_Band")
public class Band extends ScmBaseEntity {

    /**
     * PlanSource
     */
    @TableField("PlanSource")
    private String planSource;

    /**
     * PlanYear
     */
    @TableField("PlanYear")
    private Integer planYear;

    /**
     * PlanSeason
     */
    @TableField("PlanSeason")
    private String planSeason;

    /**
     * Band
     */
    @TableField("Band")
    @JsonProperty("band")
    private String bandName;

    /**
     * Platform
     */
    @TableField("Platform")
    private String platform;

    /**
     * PlanQty
     */
    @TableField("PlanQty")
    private Integer planQty;

    /**
     * PlanDevQty
     */
    @TableField("PlanDevQty")
    private Integer planDevQty;

    /**
     * PlanColorQty
     */
    @TableField("PlanColorQty")
    private Integer planColorQty;

    /**
     * FirstAuditDate
     */
    @TableField("FirstAuditDate")
    private LocalDateTime firstAuditDate;

    /**
     * EndAuditDate
     */
    @TableField("EndAuditDate")
    private LocalDateTime endAuditDate;

    /**
     * OrderDate
     */
    @TableField("OrderDate")
    private LocalDateTime orderDate;

    /**
     * ShotCompleteDate
     */
    @TableField("ShotCompleteDate")
    private LocalDateTime shotCompleteDate;

    /**
     * LinkCompleteDate
     */
    @TableField("LinkCompleteDate")
    private LocalDateTime linkCompleteDate;

    /**
     * NewDate
     */
    @TableField("NewDate")
    private LocalDateTime newDate;

}

