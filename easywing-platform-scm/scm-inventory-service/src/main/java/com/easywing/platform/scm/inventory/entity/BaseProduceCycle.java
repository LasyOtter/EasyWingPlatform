package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * BaseProduceCycle 实体
 * <p>
 * 对应表 <code>Warn_BaseProduceCycle</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Warn_BaseProduceCycle")
public class BaseProduceCycle extends ScmBaseEntity {

    /**
     * Season
     */
    @TableField("Season")
    private String season;

    /**
     * StyleType
     */
    @TableField("StyleType")
    private String styleType;

    /**
     * FirstCycle
     */
    @TableField("FirstCycle")
    private Integer firstCycle;

    /**
     * ReorderCycle
     */
    @TableField("ReorderCycle")
    private Integer reorderCycle;

}

