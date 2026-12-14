package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleDesignerCheck 实体
 * <p>
 * 对应表 <code>DS_SampleDesignerCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleDesignerCheck")
public class SampleDesignerCheck extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * ReceiveSampleDate
     */
    @TableField("ReceiveSampleDate")
    private LocalDateTime receiveSampleDate;

    /**
     * ReceiveSampleNum
     */
    @TableField("ReceiveSampleNum")
    private Integer receiveSampleNum;

    /**
     * SampleScore
     */
    @TableField("SampleScore")
    private Double sampleScore;

    /**
     * PairCompleteDate
     */
    @TableField("PairCompleteDate")
    private LocalDateTime pairCompleteDate;

    /**
     * ShotCompleteDate
     */
    @TableField("ShotCompleteDate")
    private LocalDateTime shotCompleteDate;

    /**
     * CheckCompleteDate
     */
    @TableField("CheckCompleteDate")
    private LocalDateTime checkCompleteDate;

    /**
     * DesignerOpinion
     */
    @TableField("DesignerOpinion")
    private String designerOpinion;

    /**
     * ComleteStatus
     */
    @TableField("ComleteStatus")
    private String comleteStatus;

}

