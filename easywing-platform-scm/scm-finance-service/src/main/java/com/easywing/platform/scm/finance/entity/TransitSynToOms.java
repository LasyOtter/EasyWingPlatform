package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * TransitSynToOms 实体
 * <p>
 * 对应表 <code>LOG_TransitSynToOms</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("LOG_TransitSynToOms")
public class TransitSynToOms extends ScmBaseEntity {

    /**
     * SynStatus
     */
    @TableField("SynStatus")
    private String synStatus;

    /**
     * SynLog
     */
    @TableField("SynLog")
    private String synLog;

    /**
     * SynUser
     */
    @TableField("SynUser")
    private String synUser;

    /**
     * SynDate
     */
    @TableField("SynDate")
    private LocalDateTime synDate;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * SynSource
     */
    @TableField("SynSource")
    private String synSource;

    /**
     * SynSourceRelId
     */
    @TableField("SynSourceRelId")
    private String synSourceRelId;

    /**
     * ToOmsContent
     */
    @TableField("ToOmsContent")
    private String toOmsContent;

    /**
     * OmsReturnContent
     */
    @TableField("OmsReturnContent")
    private String omsReturnContent;

    /**
     * Version
     */
    @TableField("Version")
    private String version;

}

