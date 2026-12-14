package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemProcCostLine 实体
 * <p>
 * 对应表 <code>EXT_ItemProcCostLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProcCostLine")
public class ItemProcCostLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * CheckProcGradeId
     */
    @TableField("CheckProcGradeId")
    private String checkProcGradeId;

    /**
     * IsRelMtrCoefficient
     */
    @TableField("IsRelMtrCoefficient")
    private Boolean isRelMtrCoefficient;

    /**
     * StandardTaskTime
     */
    @TableField("StandardTaskTime")
    private Double standardTaskTime;

    /**
     * CheckTaskTime
     */
    @TableField("CheckTaskTime")
    private Double checkTaskTime;

    /**
     * ProcPrice
     */
    @TableField("ProcPrice")
    private Double procPrice;

    /**
     * Equipment
     */
    @TableField("Equipment")
    private String equipment;

    /**
     * ProcDesc
     */
    @TableField("ProcDesc")
    private String procDesc;

    /**
     * HourlySalaryCpt
     */
    @TableField("HourlySalaryCpt")
    private Double hourlySalaryCpt;

}

