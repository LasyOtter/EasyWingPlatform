package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工序模板明细 实体
 * <p>
 * 对应表 <code>EXT_ItemProcTplLine</code>。同一模板内工序档案（ProcDataId）不可重复。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProcTplLine")
public class ItemProcTplLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    @TableField("HeadId")
    private String headId;

    /** 工序档案（EXT_ItemProcData.Id） */
    @TableField("ProcDataId")
    private String procDataId;

    @TableField("ProcName")
    private String procName;

    @TableField("ProcDesc")
    private String procDesc;

    @TableField("RankNo")
    private Integer rankNo;
}
