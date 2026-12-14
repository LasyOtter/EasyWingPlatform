package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Transaction 实体
 * <p>
 * 对应表 <code>MTR_Transaction</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_Transaction")
public class Transaction extends ScmBaseEntity {

    /**
     * TransactionType
     */
    @TableField("TransactionType")
    private String transactionType;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * TransactionQty
     */
    @TableField("TransactionQty")
    private Double transactionQty;

    /**
     * SourceHeadId
     */
    @TableField("SourceHeadId")
    private String sourceHeadId;

    /**
     * SourceLineId
     */
    @TableField("SourceLineId")
    private String sourceLineId;

}

