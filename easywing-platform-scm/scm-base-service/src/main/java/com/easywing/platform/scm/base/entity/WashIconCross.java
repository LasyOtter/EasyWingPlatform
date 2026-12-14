package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * WashIconCross 实体
 * <p>
 * 对应表 <code>BASE_WashIconCross</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_WashIconCross")
public class WashIconCross extends ScmBaseEntity {

    /**
     * WashId
     */
    @TableField("WashId")
    private String washId;

    /**
     * WashIconId
     */
    @TableField("WashIconId")
    private String washIconId;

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

}

