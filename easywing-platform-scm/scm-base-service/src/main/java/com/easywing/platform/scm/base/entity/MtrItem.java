package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MtrItem 实体
 * <p>
 * 对应表 <code>BASE_MtrItem</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_MtrItem")
public class MtrItem extends ScmBaseEntity {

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
     * CostCategory
     */
    @TableField("CostCategory")
    private String costCategory;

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

