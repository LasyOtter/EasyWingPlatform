package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleOrder 实体
 * <p>
 * 对应表 <code>DS_SampleOrder</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleOrder")
public class SampleOrder extends ScmBaseEntity {

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 颜色ID。原系统样衣工单的唯一性为「设计 + 颜色 + 样板类别」。
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * Reason
     */
    @TableField("Reason")
    private String reason;

    /**
     * SampleTime
     */
    @TableField("SampleTime")
    private Integer sampleTime;

    /**
     * SampleNum
     */
    @TableField("SampleNum")
    private Integer sampleNum;

    /**
     * IsMtrReady
     */
    @TableField("IsMtrReady")
    private Boolean isMtrReady;

    /**
     * DevelopType
     */
    @TableField("DevelopType")
    private String developType;

    /**
     * DevelopVdId
     */
    @TableField("DevelopVdId")
    private String developVdId;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

    /**
     * SampleRemark
     */
    @TableField("SampleRemark")
    private String sampleRemark;

    /**
     * DoSampleRemark
     */
    @TableField("DoSampleRemark")
    private String doSampleRemark;

}

