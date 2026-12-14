package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * StorageQualityLine 实体
 * <p>
 * 对应表 <code>PO_StorageQualityLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_StorageQualityLine")
public class StorageQualityLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * StorageQty
     */
    @TableField("StorageQty")
    private Double storageQty;

    /**
     * UnitPrice
     */
    @TableField("UnitPrice")
    private Double unitPrice;

    /**
     * WarehouseId
     */
    @TableField("WarehouseId")
    private String warehouseId;

}

