package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工序模板主表 实体
 * <p>
 * 对应表 <code>EXT_ItemProcTplHeader</code>。原系统结构为「头 + 明细」：
 * 头存品类（StyleTypeDataId）与模板名称（TplName），明细存具体工序，在
 * {@link ItemProcTplLine}。早期新库把明细列错误地建在了头表上，已按原模型修正。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProcTplHeader")
public class ItemProcTplHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /** 品类（EXT_ItemStyleTypeData.Id） */
    @TableField("StyleTypeDataId")
    private String styleTypeDataId;

    /** 模板名称（同品类内唯一） */
    @TableField("TplName")
    private String tplName;
}
