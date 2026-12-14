package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleCut 实体
 * <p>
 * 对应表 <code>DS_SampleCut</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleCut")
public class SampleCut extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * MtrCompleteDate
     */
    @TableField("MtrCompleteDate")
    private LocalDateTime mtrCompleteDate;

    /**
     * DosingCompleteDate
     */
    @TableField("DosingCompleteDate")
    private LocalDateTime dosingCompleteDate;

    /**
     * DosingUser
     */
    @TableField("DosingUser")
    private String dosingUser;

    /**
     * CutUser
     */
    @TableField("CutUser")
    private String cutUser;

    /**
     * CutNum
     */
    @TableField("CutNum")
    private Integer cutNum;

    /**
     * CutUnitPrice
     */
    @TableField("CutUnitPrice")
    private Double cutUnitPrice;

    /**
     * DelayReason
     */
    @TableField("DelayReason")
    private String delayReason;

    /**
     * CutCompleteDate
     */
    @TableField("CutCompleteDate")
    private LocalDateTime cutCompleteDate;

    /**
     * ReceiveEmbroiderDate
     */
    @TableField("ReceiveEmbroiderDate")
    private LocalDateTime receiveEmbroiderDate;

    /**
     * CutRemark
     */
    @TableField("CutRemark")
    private String cutRemark;

    /**
     * ComleteStatus
     */
    @TableField("ComleteStatus")
    private String comleteStatus;

    /**
     * JxMonth
     */
    @TableField("JxMonth")
    private LocalDateTime jxMonth;

    /**
     * JxAmt
     */
    @TableField("JxAmt")
    private Double jxAmt;

}

