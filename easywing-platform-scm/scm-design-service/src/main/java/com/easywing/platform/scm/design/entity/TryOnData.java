package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * TryOnData 实体
 * <p>
 * 对应表 <code>DS_TryOnData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_TryOnData")
public class TryOnData extends ScmBaseEntity {

    /**
     * TryOnUser
     */
    @TableField("TryOnUser")
    private String tryOnUser;

    /**
     * Weight
     */
    @TableField("Weight")
    private String weight;

    /**
     * Height
     */
    @TableField("Height")
    private String height;

    /**
     * BWH
     */
    @TableField("BWH")
    @JsonProperty("bWH")
    private String bWH;

    /**
     * ShoulderWidth
     */
    @TableField("ShoulderWidth")
    private String shoulderWidth;

    /**
     * UsualSize
     */
    @TableField("UsualSize")
    private String usualSize;

    /**
     * TryOnSize
     */
    @TableField("TryOnSize")
    private String tryOnSize;

    /**
     * RecommendSize
     */
    @TableField("RecommendSize")
    private String recommendSize;

    /**
     * TryOnEffect
     */
    @TableField("TryOnEffect")
    private String tryOnEffect;

    /**
     * TryOnExperience
     */
    @TableField("TryOnExperience")
    private String tryOnExperience;

    /**
     * Physique
     */
    @TableField("Physique")
    private String physique;

}

