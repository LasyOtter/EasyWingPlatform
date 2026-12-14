package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 客户管理 实体
 * <p>
 * 对应表 <code>Customer</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Customer")
public class Customer extends ScmBaseEntity {

    /**
     * CustomerCode
     */
    @TableField("CustomerCode")
    private String customerCode;

    /**
     * CustomerName
     */
    @TableField("CustomerName")
    private String customerName;

    /**
     * CustomerType
     */
    @TableField("CustomerType")
    private String customerType;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * CreditLimit
     */
    @TableField("CreditLimit")
    private Double creditLimit;

    /**
     * Region
     */
    @TableField("Region")
    private String region;

    /**
     * Address
     */
    @TableField("Address")
    private String address;

    /**
     * OwnerUserId
     */
    @TableField("OwnerUserId")
    private String ownerUserId;

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

}

