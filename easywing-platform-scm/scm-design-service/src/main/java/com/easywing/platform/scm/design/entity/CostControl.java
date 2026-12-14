package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * CostControl 实体
 * <p>
 * 对应表 <code>DS_CostControl</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_CostControl")
public class CostControl extends ScmBaseEntity {

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * MtrCost
     */
    @TableField("MtrCost")
    private Double mtrCost;

    /**
     * ProcCost
     */
    @TableField("ProcCost")
    private Double procCost;

    /**
     * SecProcTech
     */
    @TableField("SecProcTech")
    private Double secProcTech;

    /**
     * Accessories
     */
    @TableField("Accessories")
    private Double accessories;

}

