package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 地区字典 实体
 * <p>
 * 对应表 <code>BASE_Region</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_Region")
public class Region extends ScmIntIdEntity {

    /**
     * region_id
     */
    @TableField("region_id")
    private String regionid;

    /**
     * region_code
     */
    @TableField("region_code")
    private String regioncode;

    /**
     * region_name
     */
    @TableField("region_name")
    private String regionname;

    /**
     * parent_id
     */
    @TableField("parent_id")
    private String parentid;

    /**
     * region_level
     */
    @TableField("region_level")
    private String regionlevel;

    /**
     * region_order
     */
    @TableField("region_order")
    private String regionorder;

    /**
     * region_name_en
     */
    @TableField("region_name_en")
    private String regionnameen;

    /**
     * region_shortname_en
     */
    @TableField("region_shortname_en")
    private String regionshortnameen;

    /**
     * region_area
     */
    @TableField("region_area")
    private String regionarea;

}

