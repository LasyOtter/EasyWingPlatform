package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 颜色字典 实体
 * <p>
 * 对应表 <code>BASE_Color</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_Color")
public class Color extends ScmBaseEntity {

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
     * CnCode
     */
    @TableField("CnCode")
    private String cnCode;

    /**
     * Color16
     */
    @TableField("Color16")
    private String color16;

    /**
     * ColorRGB
     */
    @TableField("ColorRGB")
    private String colorRGB;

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

    /**
     * PoColorCategory
     */
    @TableField("PoColorCategory")
    private String poColorCategory;

    /**
     * PoRemark
     */
    @TableField("PoRemark")
    private String poRemark;

    /**
     * PoCreateDate
     */
    @TableField("PoCreateDate")
    private LocalDateTime poCreateDate;

    /**
     * PoCreateBy
     */
    @TableField("PoCreateBy")
    private String poCreateBy;

    /**
     * PoModifyBy
     */
    @TableField("PoModifyBy")
    private String poModifyBy;

    /**
     * PoModifyDate
     */
    @TableField("PoModifyDate")
    private LocalDateTime poModifyDate;

}

