package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 客户结算 实体
 * <p>
 * 对应表 <code>CustomerSettlement</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("CustomerSettlement")
public class CustomerSettlement extends ScmBaseEntity {

    /**
     * CustomerId
     */
    @TableField("CustomerId")
    private String customerId;

    /**
     * CreditDays
     */
    @TableField("CreditDays")
    private Integer creditDays;

    /**
     * Currency
     */
    @TableField("Currency")
    private String currency;

    /**
     * TaxRate
     */
    @TableField("TaxRate")
    private Double taxRate;

    /**
     * SettlementType
     */
    @TableField("SettlementType")
    private String settlementType;

    /**
     * BankName
     */
    @TableField("BankName")
    private String bankName;

    /**
     * BankAccount
     */
    @TableField("BankAccount")
    private String bankAccount;

}

