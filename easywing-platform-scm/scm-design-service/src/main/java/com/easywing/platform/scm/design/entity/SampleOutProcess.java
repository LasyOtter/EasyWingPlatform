package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleOutProcess 实体
 * <p>
 * 对应表 <code>DS_SampleOutProcess</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleOutProcess")
public class SampleOutProcess extends ScmBaseEntity {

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
     * ProcessPrice
     */
    @TableField("ProcessPrice")
    private Double processPrice;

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
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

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

}

