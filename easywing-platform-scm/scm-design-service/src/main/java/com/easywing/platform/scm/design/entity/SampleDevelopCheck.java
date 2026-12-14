package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleDevelopCheck 实体
 * <p>
 * 对应表 <code>DS_SampleDevelopCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleDevelopCheck")
public class SampleDevelopCheck extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * CheckDate
     */
    @TableField("CheckDate")
    private LocalDateTime checkDate;

    /**
     * CheckMan
     */
    @TableField("CheckMan")
    private String checkMan;

    /**
     * PaperOpinion
     */
    @TableField("PaperOpinion")
    private String paperOpinion;

    /**
     * TechOpinion
     */
    @TableField("TechOpinion")
    private String techOpinion;

    /**
     * CheckResultCategory
     */
    @TableField("CheckResultCategory")
    private String checkResultCategory;

    /**
     * CheckResultDate
     */
    @TableField("CheckResultDate")
    private LocalDateTime checkResultDate;

    /**
     * CheckRemark
     */
    @TableField("CheckRemark")
    private String checkRemark;

}

