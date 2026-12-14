package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Warehouse 实体
 * <p>
 * 对应表 <code>SYS_Warehouse</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SYS_Warehouse")
public class Warehouse extends ScmAuditBase {

    @TableId(value = "WarehouseId", type = IdType.AUTO)
    private Integer warehouseId;

    /**
     * WarehouseName
     */
    @TableField("WarehouseName")
    private String warehouseName;

    /**
     * WarehouseCode
     */
    @TableField("WarehouseCode")
    private String warehouseCode;

    /**
     * OrganizationId
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * Rank
     */
    @TableField("Rank")
    private Integer rank;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

}

