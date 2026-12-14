package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 仓库管理 实体
 * <p>
 * 对应表 <code>MTR_Warehouse</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_Warehouse")
public class Warehouse extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * WarehouseCategory
     */
    @TableField("WarehouseCategory")
    private String warehouseCategory;

    /**
     * WarehouseName
     */
    @TableField("WarehouseName")
    private String warehouseName;

    /**
     * Warehousemark
     */
    @TableField("Warehousemark")
    private String warehousemark;

    /**
     * WarehouseCode
     */
    @TableField("WarehouseCode")
    private String warehouseCode;

    /**
     * DayTakeMaxQty
     */
    @TableField("DayTakeMaxQty")
    private Double dayTakeMaxQty;

    /**
     * ParentId
     */
    @TableField("ParentId")
    private String parentId;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

}

