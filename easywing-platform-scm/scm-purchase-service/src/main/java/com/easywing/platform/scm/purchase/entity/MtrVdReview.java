package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * MtrVdReview 实体
 * <p>
 * 对应表 <code>VD_MtrVdReview</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("VD_MtrVdReview")
public class MtrVdReview extends ScmBaseEntity {

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * CurRevCycle
     */
    @TableField("CurRevCycle")
    private String curRevCycle;

    /**
     * CurRevStatus
     */
    @TableField("CurRevStatus")
    private String curRevStatus;

    /**
     * CurValidityStart
     */
    @TableField("CurValidityStart")
    private LocalDateTime curValidityStart;

    /**
     * CurValidityEnd
     */
    @TableField("CurValidityEnd")
    private LocalDateTime curValidityEnd;

    /**
     * ReviewHis
     */
    @TableField("ReviewHis")
    private String reviewHis;

    /**
     * NewRevCycle
     */
    @TableField("NewRevCycle")
    private String newRevCycle;

    /**
     * NewValidityStart
     */
    @TableField("NewValidityStart")
    private LocalDateTime newValidityStart;

    /**
     * NewValidityEnd
     */
    @TableField("NewValidityEnd")
    private LocalDateTime newValidityEnd;

    /**
     * CycleStatusUpdDate
     */
    @TableField("CycleStatusUpdDate")
    private LocalDateTime cycleStatusUpdDate;

}

