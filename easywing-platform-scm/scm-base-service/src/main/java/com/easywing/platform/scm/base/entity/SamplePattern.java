package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * SamplePattern 实体
 * <p>
 * 对应表 <code>BASE_SamplePattern</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_SamplePattern")
public class SamplePattern extends ScmBaseEntity {

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * Code
     */
    @TableField("Code")
    private String code;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * Describe
     */
    @TableField("Describe")
    private String describe;

    /**
     * Deduction
     */
    @TableField("Deduction")
    private Double deduction;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

}

