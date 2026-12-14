package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemTechData 实体
 * <p>
 * 对应表 <code>EXT_ItemTechData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemTechData")
public class ItemTechData extends ScmBaseEntity {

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
     * TechDesc
     */
    @TableField("TechDesc")
    private String techDesc;

    /**
     * ProcGradeId
     */
    @TableField("ProcGradeId")
    private String procGradeId;

}

