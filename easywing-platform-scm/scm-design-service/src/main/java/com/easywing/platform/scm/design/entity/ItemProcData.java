package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemProcData 实体
 * <p>
 * 对应表 <code>EXT_ItemProcData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProcData")
public class ItemProcData extends ScmBaseEntity {

    /** 工序编码（全局唯一，原 _Add 校验） */
    @TableField("ProcCode")
    private String procCode;

    /** 部件ID（EXT_ItemPartData.Id） */
    @TableField("PartId")
    private String partId;

    /** 部件名称（冗余，原 _Data 回填） */
    @TableField("PartName")
    private String partName;

    /** 部件编码（冗余，原 _Data 回填） */
    @TableField("PartCode")
    private String partCode;

    /**
     * ProcName
     */
    @TableField("ProcName")
    private String procName;

    /**
     * ProcDesc
     */
    @TableField("ProcDesc")
    private String procDesc;

    /**
     * ProcGradeId
     */
    @TableField("ProcGradeId")
    private String procGradeId;

    /**
     * TaskTime
     */
    @TableField("TaskTime")
    private Double taskTime;

    /**
     * Equipment
     */
    @TableField("Equipment")
    private String equipment;

}

