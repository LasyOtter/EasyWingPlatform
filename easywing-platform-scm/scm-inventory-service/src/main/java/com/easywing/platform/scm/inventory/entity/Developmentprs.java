package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Developmentprs 实体
 * <p>
 * 对应表 <code>Warn_Developmentprs</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Warn_Developmentprs")
public class Developmentprs extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * EmSubmitDate
     */
    @TableField("EmSubmitDate")
    private LocalDateTime emSubmitDate;

    /**
     * HomMtrToHouseDate
     */
    @TableField("HomMtrToHouseDate")
    private LocalDateTime homMtrToHouseDate;

    /**
     * PaperReviseCompleteDate
     */
    @TableField("PaperReviseCompleteDate")
    private LocalDateTime paperReviseCompleteDate;

    /**
     * PaperReviseDate
     */
    @TableField("PaperReviseDate")
    private LocalDateTime paperReviseDate;

    /**
     * DubCompleteDate
     */
    @TableField("DubCompleteDate")
    private LocalDateTime dubCompleteDate;

    /**
     * HomColorUnSendReason
     */
    @TableField("HomColorUnSendReason")
    private String homColorUnSendReason;

    /**
     * CostAuditDate
     */
    @TableField("CostAuditDate")
    private LocalDateTime costAuditDate;

    /**
     * ReceiveHeadSampleDate
     */
    @TableField("ReceiveHeadSampleDate")
    private LocalDateTime receiveHeadSampleDate;

    /**
     * ReceiveReproductionSampleDate
     */
    @TableField("ReceiveReproductionSampleDate")
    private LocalDateTime receiveReproductionSampleDate;

    /**
     * SendReproductionSampleDate
     */
    @TableField("SendReproductionSampleDate")
    private LocalDateTime sendReproductionSampleDate;

    /**
     * ReceiveAddColorSampleDate
     */
    @TableField("ReceiveAddColorSampleDate")
    private LocalDateTime receiveAddColorSampleDate;

    /**
     * SendAddColorSampleDate
     */
    @TableField("SendAddColorSampleDate")
    private LocalDateTime sendAddColorSampleDate;

    /**
     * SendModelSampleDate
     */
    @TableField("SendModelSampleDate")
    private LocalDateTime sendModelSampleDate;

    /**
     * ReceiveModelSampleDate
     */
    @TableField("ReceiveModelSampleDate")
    private LocalDateTime receiveModelSampleDate;

    /**
     * ReceiveHomColorSampleDate
     */
    @TableField("ReceiveHomColorSampleDate")
    private LocalDateTime receiveHomColorSampleDate;

    /**
     * SendHomColorSampleDate
     */
    @TableField("SendHomColorSampleDate")
    private LocalDateTime sendHomColorSampleDate;

    /**
     * ItemBomCompleteDate
     */
    @TableField("ItemBomCompleteDate")
    private LocalDateTime itemBomCompleteDate;

    /**
     * DevCheckComleteDate
     */
    @TableField("DevCheckComleteDate")
    private LocalDateTime devCheckComleteDate;

    /**
     * HomColorQty
     */
    @TableField("HomColorQty")
    private Integer homColorQty;

    /**
     * DoubleSampleDubVdId
     */
    @TableField("DoubleSampleDubVdId")
    private String doubleSampleDubVdId;

    /**
     * DoubleSampleDubVdId2
     */
    @TableField("DoubleSampleDubVdId2")
    private String doubleSampleDubVdId2;

    /**
     * AllotUser
     */
    @TableField("AllotUser")
    private String allotUser;

    /**
     * AllotDate
     */
    @TableField("AllotDate")
    private LocalDateTime allotDate;

    /**
     * TakeBackDate
     */
    @TableField("TakeBackDate")
    private LocalDateTime takeBackDate;

}

