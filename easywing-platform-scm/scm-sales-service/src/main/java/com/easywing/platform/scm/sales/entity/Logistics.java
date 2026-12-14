package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 物流管理 实体
 * <p>
 * 对应表 <code>Logistics</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Logistics")
public class Logistics extends ScmBaseEntity {

    /**
     * LogisticsNum
     */
    @TableField("LogisticsNum")
    private String logisticsNum;

    /**
     * OrderId
     */
    @TableField("OrderId")
    private String orderId;

    /**
     * DeliveryId
     */
    @TableField("DeliveryId")
    private String deliveryId;

    /**
     * Carrier
     */
    @TableField("Carrier")
    private String carrier;

    /**
     * CarrierNum
     */
    @TableField("CarrierNum")
    private String carrierNum;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

    /**
     * ShipDate
     */
    @TableField("ShipDate")
    private LocalDateTime shipDate;

    /**
     * SignDate
     */
    @TableField("SignDate")
    private LocalDateTime signDate;

}

