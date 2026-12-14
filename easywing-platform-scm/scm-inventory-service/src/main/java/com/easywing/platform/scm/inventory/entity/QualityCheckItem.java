package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * QualityCheckItem 实体
 * <p>
 * 对应表 <code>MTR_QualityCheckItem</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_QualityCheckItem")
public class QualityCheckItem extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * MtrType
     */
    @TableField("MtrType")
    private String mtrType;

    /**
     * CheckItem
     */
    @TableField("CheckItem")
    private String checkItem;

    /**
     * CheckMethod
     */
    @TableField("CheckMethod")
    private String checkMethod;

    /**
     * CheckCategory
     */
    @TableField("CheckCategory")
    private String checkCategory;

    /**
     * ElasticAttr
     */
    @TableField("ElasticAttr")
    private String elasticAttr;

    /**
     * CheckStandard
     */
    @TableField("CheckStandard")
    private String checkStandard;

}

