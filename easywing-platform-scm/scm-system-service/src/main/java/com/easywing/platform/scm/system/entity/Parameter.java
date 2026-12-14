package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Parameter 实体
 * <p>
 * 对应表 <code>Sys_Parameter</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Sys_Parameter")
public class Parameter extends ScmIntIdEntity {

    /**
     * ParaType
     */
    @TableField("ParaType")
    private String paraType;

    /**
     * ParaCode
     */
    @TableField("ParaCode")
    private String paraCode;

    /**
     * ParaValue
     */
    @TableField("ParaValue")
    private String paraValue;

}

