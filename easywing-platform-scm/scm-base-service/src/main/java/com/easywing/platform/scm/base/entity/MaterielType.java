package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 物料分类 实体
 * <p>
 * 对应表 <code>BASE_MaterielType</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_MaterielType")
public class MaterielType extends ScmBaseEntity {

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * EnName
     */
    @TableField("EnName")
    private String enName;

    /**
     * Code
     */
    @TableField("Code")
    private String code;

    /**
     * Loss
     */
    @TableField("Loss")
    private Double loss;

    /**
     * IsTesting
     */
    @TableField("IsTesting")
    private Integer isTesting;

    /**
     * ParentId
     */
    @TableField("ParentId")
    private String parentId;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

}

