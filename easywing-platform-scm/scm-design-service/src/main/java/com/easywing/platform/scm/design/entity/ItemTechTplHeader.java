package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工艺模板主表 实体
 * <p>
 * 对应表 <code>EXT_ItemTechTplHeader</code>（原库为「头 + 明细」结构，新库此前缺表）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemTechTplHeader")
public class ItemTechTplHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /** 品类（EXT_ItemStyleTypeData.Id） */
    @TableField("StyleTypeDataId")
    private String styleTypeDataId;

    /** 模板名称（同品类内唯一） */
    @TableField("TplName")
    private String tplName;
}
