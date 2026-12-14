package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemProduceProc 实体
 * <p>
 * 对应表 <code>EXT_ItemProduceProc</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("EXT_ItemProduceProc")
public class ItemProduceProc extends ScmBaseEntity {

    /**
     * ProcName
     */
    @TableField("ProcName")
    private String procName;

    /**
     * Complexity
     */
    @TableField("Complexity")
    private String complexity;

}

