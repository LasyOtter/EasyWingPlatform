package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 销售订单 实体
 * <p>
 * 对应表 <code>SO_Header</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SO_Header")
public class SoHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * CustomerId
     */
    @TableField("CustomerId")
    private String customerId;

    /**
     * OrderStatus
     */
    @TableField("OrderStatus")
    private String orderStatus;

    /**
     * OrderDate
     */
    @TableField("OrderDate")
    private LocalDateTime orderDate;

    /**
     * DeliveryDate
     */
    @TableField("DeliveryDate")
    private LocalDateTime deliveryDate;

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
     * TotalQty
     */
    @TableField("TotalQty")
    private Double totalQty;

    /**
     * TotalAmount
     */
    @TableField("TotalAmount")
    private Double totalAmount;

    /**
     * SourceOrderNum
     */
    @TableField("SourceOrderNum")
    private String sourceOrderNum;

    /**
     * SignDate
     */
    @TableField("SignDate")
    private LocalDateTime signDate;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

}

