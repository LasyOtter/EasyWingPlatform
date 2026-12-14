package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SamplePaper 实体
 * <p>
 * 对应表 <code>DS_SamplePaper</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SamplePaper")
public class SamplePaper extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * ReceiveLayoutDate
     */
    @TableField("ReceiveLayoutDate")
    private LocalDateTime receiveLayoutDate;

    /**
     * PaperUser
     */
    @TableField("PaperUser")
    private String paperUser;

    /**
     * PaperCategory
     */
    @TableField("PaperCategory")
    private String paperCategory;

    /**
     * PaperNum
     */
    @TableField("PaperNum")
    private Integer paperNum;

    /**
     * PaparCoefficient
     */
    @TableField("PaparCoefficient")
    private Double paparCoefficient;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

    /**
     * PaperRemark
     */
    @TableField("PaperRemark")
    private String paperRemark;

    /**
     * ComleteStatus
     */
    @TableField("ComleteStatus")
    private Integer comleteStatus;

}

