package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SamplePaperProData 实体
 * <p>
 * 对应表 <code>WARN_SamplePaperProData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_SamplePaperProData")
public class SamplePaperProData extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * PaperUserOfTY
     */
    @TableField("PaperUserOfTY")
    private String paperUserOfTY;

    /**
     * PaperNum
     */
    @TableField("PaperNum")
    private String paperNum;

    /**
     * PaparCoefficient
     */
    @TableField("PaparCoefficient")
    private Double paparCoefficient;

    /**
     * CompleteDateOfTY
     */
    @TableField("CompleteDateOfTY")
    private LocalDateTime completeDateOfTY;

    /**
     * HomMtrToHouseDate
     */
    @TableField("HomMtrToHouseDate")
    private LocalDateTime homMtrToHouseDate;

    /**
     * CompleteDateOfXG
     */
    @TableField("CompleteDateOfXG")
    private LocalDateTime completeDateOfXG;

    /**
     * PaperUserOfXG
     */
    @TableField("PaperUserOfXG")
    private String paperUserOfXG;

    /**
     * SendHomColorSampleDate
     */
    @TableField("SendHomColorSampleDate")
    private LocalDateTime sendHomColorSampleDate;

}

