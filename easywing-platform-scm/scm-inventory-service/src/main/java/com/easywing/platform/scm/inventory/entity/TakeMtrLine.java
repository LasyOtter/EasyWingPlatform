package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * TakeMtrLine 实体
 * <p>
 * 对应表 <code>MTR_TakeMtrLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_TakeMtrLine")
public class TakeMtrLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * PoLineId
     */
    @TableField("PoLineId")
    private String poLineId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

    /**
     * WarehouseId
     */
    @TableField("WarehouseId")
    private String warehouseId;

    /**
     * ReqQty
     */
    @TableField("ReqQty")
    private Double reqQty;

    /**
     * TakeQty
     */
    @TableField("TakeQty")
    private Double takeQty;

}

