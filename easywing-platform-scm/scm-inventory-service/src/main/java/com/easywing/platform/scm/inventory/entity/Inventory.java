package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 库存管理 实体
 * <p>
 * 对应表 <code>MTR_Inventory</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_Inventory")
public class Inventory extends ScmBaseEntity {

    /**
     * WarehouseLocationId
     */
    @TableField("WarehouseLocationId")
    private String warehouseLocationId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * LotNumber
     */
    @TableField("LotNumber")
    private String lotNumber;

    /**
     * Quantity
     */
    @TableField("Quantity")
    private Double quantity;

}

