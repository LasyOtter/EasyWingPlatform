package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleSecProcess 实体
 * <p>
 * 对应表 <code>DS_SampleSecProcess</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleSecProcess")
public class SampleSecProcess extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * ReceiveDraftDesignDate
     */
    @TableField("ReceiveDraftDesignDate")
    private LocalDateTime receiveDraftDesignDate;

    /**
     * Merchandiser
     */
    @TableField("Merchandiser")
    private String merchandiser;

    /**
     * ProcessVdId
     */
    @TableField("ProcessVdId")
    private String processVdId;

    /**
     * ProcessPrice2
     */
    @TableField("ProcessPrice2")
    private Double processPrice2;

    /**
     * ProcessCategory
     */
    @TableField("ProcessCategory")
    private String processCategory;

    /**
     * SendDate
     */
    @TableField("SendDate")
    private LocalDateTime sendDate;

    /**
     * SendDate2
     */
    @TableField("SendDate2")
    private LocalDateTime sendDate2;

    /**
     * TakeBackdDate
     */
    @TableField("TakeBackdDate")
    private LocalDateTime takeBackdDate;

    /**
     * TakeBackdDate2
     */
    @TableField("TakeBackdDate2")
    private LocalDateTime takeBackdDate2;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

    /**
     * SetCompleteDate
     */
    @TableField("SetCompleteDate")
    private LocalDateTime setCompleteDate;

    /**
     * MerchandiserPrice
     */
    @TableField("MerchandiserPrice")
    private Double merchandiserPrice;

    /**
     * MerchandiserPrice2
     */
    @TableField("MerchandiserPrice2")
    private Double merchandiserPrice2;

    /**
     * ProcessRemark
     */
    @TableField("ProcessRemark")
    private String processRemark;

    /**
     * ComleteStatus
     */
    @TableField("ComleteStatus")
    private String comleteStatus;

    /**
     * SetCompleteBy
     */
    @TableField("SetCompleteBy")
    private String setCompleteBy;

}

