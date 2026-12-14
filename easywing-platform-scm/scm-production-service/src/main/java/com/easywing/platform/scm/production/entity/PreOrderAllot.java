package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * PreOrderAllot 实体
 * <p>
 * 对应表 <code>PDC_PreOrderAllot</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_PreOrderAllot")
public class PreOrderAllot extends ScmBaseEntity {

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * ProcessCatagory
     */
    @TableField("ProcessCatagory")
    private String processCatagory;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * Merchandiser
     */
    @TableField("Merchandiser")
    private String merchandiser;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

}

