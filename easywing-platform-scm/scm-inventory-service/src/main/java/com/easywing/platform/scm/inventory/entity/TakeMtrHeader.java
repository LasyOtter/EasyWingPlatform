package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * TakeMtrHeader 实体
 * <p>
 * 对应表 <code>MTR_TakeMtrHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_TakeMtrHeader")
public class TakeMtrHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * OrderCatagory
     */
    @TableField("OrderCatagory")
    private String orderCatagory;

    /**
     * RelOrderNum
     */
    @TableField("RelOrderNum")
    private String relOrderNum;

    /**
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * TakeUser
     */
    @TableField("TakeUser")
    private String takeUser;

    /**
     * TakeCatagory
     */
    @TableField("TakeCatagory")
    private String takeCatagory;

}

