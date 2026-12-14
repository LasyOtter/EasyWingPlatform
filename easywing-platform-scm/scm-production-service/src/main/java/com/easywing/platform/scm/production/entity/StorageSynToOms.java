package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * StorageSynToOms 实体
 * <p>
 * 对应表 <code>PDC_StorageSynToOms</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_StorageSynToOms")
public class StorageSynToOms extends ScmBaseEntity {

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
     * PdcStorageOrderId
     */
    @TableField("PdcStorageOrderId")
    private String pdcStorageOrderId;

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
     * ToSystem
     */
    @TableField("ToSystem")
    private String toSystem;

}

