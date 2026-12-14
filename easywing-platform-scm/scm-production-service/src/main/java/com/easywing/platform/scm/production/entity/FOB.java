package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * FOB 实体
 * <p>
 * 对应表 <code>PDC_FOB</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_FOB")
public class FOB extends ScmBaseEntity {

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

}

