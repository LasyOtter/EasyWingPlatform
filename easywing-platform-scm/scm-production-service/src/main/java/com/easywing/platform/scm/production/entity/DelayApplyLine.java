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
 * DelayApplyLine 实体
 * <p>
 * 对应表 <code>PDC_DelayApplyLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_DelayApplyLine")
public class DelayApplyLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * IsEffective
     */
    @TableField("IsEffective")
    private Boolean isEffective;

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
     * NewReqStorageDate
     */
    @TableField("NewReqStorageDate")
    private LocalDateTime newReqStorageDate;

    /**
     * FncNewReqStorageDate
     */
    @TableField("FncNewReqStorageDate")
    private LocalDateTime fncNewReqStorageDate;

    /**
     * DelayReason
     */
    @TableField("DelayReason")
    private String delayReason;

    /**
     * DelayRemark
     */
    @TableField("DelayRemark")
    private String delayRemark;

}

