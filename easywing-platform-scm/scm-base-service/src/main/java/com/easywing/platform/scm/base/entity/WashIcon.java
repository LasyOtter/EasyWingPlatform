package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * WashIcon 实体
 * <p>
 * 对应表 <code>BASE_WashIcon</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_WashIcon")
public class WashIcon extends ScmBaseEntity {

    /**
     * WashName
     */
    @TableField("WashName")
    private String washName;

    /**
     * WashImagePath
     */
    @TableField("WashImagePath")
    private String washImagePath;

    /**
     * WashExplain
     */
    @TableField("WashExplain")
    private String washExplain;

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
     * WashNameOfTryOnPic
     */
    @TableField("WashNameOfTryOnPic")
    private String washNameOfTryOnPic;

}

