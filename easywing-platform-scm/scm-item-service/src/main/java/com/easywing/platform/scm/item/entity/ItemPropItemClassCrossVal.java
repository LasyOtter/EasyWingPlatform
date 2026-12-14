package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemPropItemClassCrossVal 实体
 * <p>
 * 对应表 <code>DS_ItemPropItemClassCrossVal</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemPropItemClassCrossVal")
public class ItemPropItemClassCrossVal extends ScmBaseEntity {

    /**
     * ItemPropItemClassCrossId
     */
    @TableField("ItemPropItemClassCrossId")
    private String itemPropItemClassCrossId;

    /**
     * PropValue
     */
    @TableField("PropValue")
    private String propValue;

    /**
     * QueryKeyword
     */
    @TableField("QueryKeyword")
    private String queryKeyword;

    /**
     * Platform
     */
    @TableField("Platform")
    private String platform;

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
     * UpdRemark
     */
    @TableField("UpdRemark")
    private String updRemark;

}

