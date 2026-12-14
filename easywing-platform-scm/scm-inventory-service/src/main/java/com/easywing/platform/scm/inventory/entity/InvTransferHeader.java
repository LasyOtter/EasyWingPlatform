package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * InvTransferHeader 实体
 * <p>
 * 对应表 <code>MTR_InvTransferHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_InvTransferHeader")
public class InvTransferHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * WarehouseIdOut
     */
    @TableField("WarehouseIdOut")
    private String warehouseIdOut;

    /**
     * WarehouseIdIn
     */
    @TableField("WarehouseIdIn")
    private String warehouseIdIn;

}

