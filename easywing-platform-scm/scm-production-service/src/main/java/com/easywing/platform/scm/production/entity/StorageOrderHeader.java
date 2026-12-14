package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 入库单 实体
 * <p>
 * 对应表 <code>PDC_StorageOrderHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_StorageOrderHeader")
public class StorageOrderHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * PdcReserveStorageId
     */
    @TableField("PdcReserveStorageId")
    private String pdcReserveStorageId;

    /**
     * PoProductHeadId
     */
    @TableField("PoProductHeadId")
    private String poProductHeadId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * StorageCategory
     */
    @TableField("StorageCategory")
    private String storageCategory;

    /**
     * IsFirstCreate
     */
    @TableField("IsFirstCreate")
    private Boolean isFirstCreate;

}

