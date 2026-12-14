package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ReserveStorageLine 实体
 * <p>
 * 对应表 <code>PDC_ReserveStorageLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_ReserveStorageLine")
public class ReserveStorageLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * PoItemSkcId
     */
    @TableField("PoItemSkcId")
    private String poItemSkcId;

    /**
     * IsUrgent
     */
    @TableField("IsUrgent")
    private Boolean isUrgent;

    /**
     * IsExceed
     */
    @TableField("IsExceed")
    private Boolean isExceed;

    /**
     * ReserveQty
     */
    @TableField("ReserveQty")
    private Integer reserveQty;

    /**
     * ReserveReturnDate
     */
    @TableField("ReserveReturnDate")
    private LocalDateTime reserveReturnDate;

    /**
     * ReserveReturnTime
     */
    @TableField("ReserveReturnTime")
    private String reserveReturnTime;

}

