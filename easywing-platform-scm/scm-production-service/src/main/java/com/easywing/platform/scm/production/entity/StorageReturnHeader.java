package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 退货入库 实体
 * <p>
 * 对应表 <code>PDC_StorageReturnHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_StorageReturnHeader")
public class StorageReturnHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * PdcReserveStorageId
     */
    @TableField("PdcReserveStorageId")
    private String pdcReserveStorageId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /** 退货总金额（供财务退货结算校验：退款金额不得大于退货金额） */
    @TableField("TotalReturnAmt")
    private Double totalReturnAmt;

}

