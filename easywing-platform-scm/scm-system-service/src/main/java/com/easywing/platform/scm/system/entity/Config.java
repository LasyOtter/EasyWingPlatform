package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Config 实体
 * <p>
 * 对应表 <code>Sys_Config</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Sys_Config")
public class Config extends ScmIntIdEntity {

    /**
     * IsEnable
     */
    @TableField("IsEnable")
    private Boolean isEnable;

    /**
     * ParaType
     */
    @TableField("ParaType")
    private Integer paraType;

    /**
     * ParaDesc
     */
    @TableField("ParaDesc")
    private String paraDesc;

    /**
     * ParaCode
     */
    @TableField("ParaCode")
    private String paraCode;

    /**
     * ParaValue
     */
    @TableField("ParaValue")
    private String paraValue;

    /**
     * ParaValue2
     */
    @TableField("ParaValue2")
    private String paraValue2;

    /**
     * ParaValue3
     */
    @TableField("ParaValue3")
    private String paraValue3;

    /**
     * ParaValue4
     */
    @TableField("ParaValue4")
    private String paraValue4;

    /**
     * ParaValue5
     */
    @TableField("ParaValue5")
    private String paraValue5;

    /**
     * ParaValue6
     */
    @TableField("ParaValue6")
    private String paraValue6;

    /**
     * ParaValue7
     */
    @TableField("ParaValue7")
    private String paraValue7;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

}

