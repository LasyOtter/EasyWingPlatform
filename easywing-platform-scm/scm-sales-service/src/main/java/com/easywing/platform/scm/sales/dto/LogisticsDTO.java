package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.Logistics;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * LogisticsDTO（API 文档 §13，数据库表 `Logistics`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LogisticsDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** LogisticsNum */
    private String logisticsNum;

    /** OrderId */
    private String orderId;

    /** DeliveryId */
    private String deliveryId;

    /** Carrier */
    private String carrier;

    /** CarrierNum */
    private String carrierNum;

    /** Status */
    private String status;

    /** ShipDate */
    private LocalDateTime shipDate;

    /** SignDate */
    private LocalDateTime signDate;

    /** 实体 -> DTO（§13 字段映射） */
    public static LogisticsDTO fromEntity(Logistics e) {
        if (e == null) {
            return null;
        }
        LogisticsDTO d = new LogisticsDTO();
        d.setId(e.getId());
        d.setLogisticsNum(e.getLogisticsNum());
        d.setOrderId(e.getOrderId());
        d.setDeliveryId(e.getDeliveryId());
        d.setCarrier(e.getCarrier());
        d.setCarrierNum(e.getCarrierNum());
        d.setStatus(e.getStatus());
        d.setShipDate(e.getShipDate());
        d.setSignDate(e.getSignDate());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
