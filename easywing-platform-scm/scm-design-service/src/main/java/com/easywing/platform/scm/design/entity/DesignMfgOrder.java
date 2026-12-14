package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DesignMfgOrder 实体
 * <p>
 * 对应表 <code>DS_DesignMfgOrder</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignMfgOrder")
public class DesignMfgOrder extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

}

