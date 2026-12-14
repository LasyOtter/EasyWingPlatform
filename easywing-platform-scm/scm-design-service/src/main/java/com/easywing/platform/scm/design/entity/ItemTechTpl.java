package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemTechTpl 实体
 * <p>
 * 对应表 <code>EXT_ItemTechTpl</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemTechTpl")
public class ItemTechTpl extends ScmBaseEntity {

    /**
     * StyleTypeDataId
     */
    @TableField("StyleTypeDataId")
    private String styleTypeDataId;

    /** 品类描述名称（原模型字段，Excel 导入必填项） */
    @TableField("StyleTypeDesc")
    private String styleTypeDesc;

    /** 工艺数据ID（EXT_ItemTechData.Id） */
    @TableField("TechDataId")
    private String techDataId;

    /**
     * TechDesc
     */
    @TableField("TechDesc")
    private String techDesc;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * LineId
     */
    @TableField("LineId")
    private String lineId;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

}

