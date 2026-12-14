package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleCheck 实体
 * <p>
 * 对应表 <code>PDC_SampleCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_SampleCheck")
public class SampleCheck extends ScmBaseEntity {

    /**
     * PoItemSkcId
     */
    @TableField("PoItemSkcId")
    private String poItemSkcId;

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * SampleStatus
     */
    @TableField("SampleStatus")
    private String sampleStatus;

    /**
     * SampleDate
     */
    @TableField("SampleDate")
    private LocalDateTime sampleDate;

    /**
     * SampleNum
     */
    @TableField("SampleNum")
    private String sampleNum;

    /**
     * SampleIamgePath
     */
    @TableField("SampleIamgePath")
    private String sampleIamgePath;

    /**
     * SampleDateZq
     */
    @TableField("SampleDateZq")
    private LocalDateTime sampleDateZq;

    /**
     * SampleIamgePathZq
     */
    @TableField("SampleIamgePathZq")
    private String sampleIamgePathZq;

    /**
     * SampleDateWq
     */
    @TableField("SampleDateWq")
    private LocalDateTime sampleDateWq;

    /**
     * SampleIamgePathWq
     */
    @TableField("SampleIamgePathWq")
    private String sampleIamgePathWq;

    /**
     * SampleIamgePathWqFirst
     */
    @TableField("SampleIamgePathWqFirst")
    private String sampleIamgePathWqFirst;

    /**
     * SampleSldCheckResult
     */
    @TableField("SampleSldCheckResult")
    private String sampleSldCheckResult;

    /**
     * SampleIamgePathSldCheck
     */
    @TableField("SampleIamgePathSldCheck")
    private String sampleIamgePathSldCheck;

    /**
     * SampleDateWq2
     */
    @TableField("SampleDateWq2")
    private LocalDateTime sampleDateWq2;

    /**
     * SampleDateWq3
     */
    @TableField("SampleDateWq3")
    private LocalDateTime sampleDateWq3;

    /**
     * SampleIamgePathWq2
     */
    @TableField("SampleIamgePathWq2")
    private String sampleIamgePathWq2;

    /**
     * SampleIamgePathWq3
     */
    @TableField("SampleIamgePathWq3")
    private String sampleIamgePathWq3;

    /**
     * SampleDateWqResult1
     */
    @TableField("SampleDateWqResult1")
    private String sampleDateWqResult1;

    /**
     * SampleDateWqResult2
     */
    @TableField("SampleDateWqResult2")
    private String sampleDateWqResult2;

    /**
     * SampleDateWqResult3
     */
    @TableField("SampleDateWqResult3")
    private String sampleDateWqResult3;

    /**
     * SampleResult
     */
    @TableField("SampleResult")
    private String sampleResult;

    /**
     * SampleDateWqRemark1
     */
    @TableField("SampleDateWqRemark1")
    private String sampleDateWqRemark1;

    /**
     * SampleDateWqRemark2
     */
    @TableField("SampleDateWqRemark2")
    private String sampleDateWqRemark2;

    /**
     * SampleDateWqRemark3
     */
    @TableField("SampleDateWqRemark3")
    private String sampleDateWqRemark3;

}

