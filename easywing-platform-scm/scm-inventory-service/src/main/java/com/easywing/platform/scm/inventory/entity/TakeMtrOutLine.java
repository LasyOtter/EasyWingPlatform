package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * TakeMtrOutLine 实体
 * <p>
 * 对应表 <code>MTR_TakeMtrOutLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_TakeMtrOutLine")
public class TakeMtrOutLine extends ScmAuditBase {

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
     * TakeLineId
     */
    @TableField("TakeLineId")
    private String takeLineId;

    /**
     * WarehouseId
     */
    @TableField("WarehouseId")
    private String warehouseId;

    /**
     * TakeOutQty
     */
    @TableField("TakeOutQty")
    private Double takeOutQty;

}

