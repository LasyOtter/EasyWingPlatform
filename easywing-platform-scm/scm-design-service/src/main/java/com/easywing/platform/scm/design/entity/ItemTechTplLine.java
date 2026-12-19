package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工艺模板明细 实体
 * <p>
 * 对应表 <code>EXT_ItemTechTplLine</code>。同一模板内工艺数据（TechDataId）不可重复。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemTechTplLine")
public class ItemTechTplLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    @TableField("HeadId")
    private String headId;

    /** 工艺数据（EXT_ItemTechData.Id） */
    @TableField("TechDataId")
    private String techDataId;

    @TableField("ProcName")
    private String procName;

    @TableField("TechDesc")
    private String techDesc;

    @TableField("RankNo")
    private Integer rankNo;
}
