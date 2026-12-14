package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DesignMfgTplMeasureLine 实体
 * <p>
 * 对应表 <code>DS_DesignMfgTplMeasureLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignMfgTplMeasureLine")
public class DesignMfgTplMeasureLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MeasurePart
     */
    @TableField("MeasurePart")
    private String measurePart;

    /**
     * MeasureMethod
     */
    @TableField("MeasureMethod")
    private String measureMethod;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

}

