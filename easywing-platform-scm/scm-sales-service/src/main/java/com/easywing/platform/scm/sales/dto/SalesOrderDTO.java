package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.SoHeader;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * SalesOrderDTO（API 文档 §13，数据库表 `SO_Header`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SalesOrderDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** HeadId */
    private String headId;

    /** OrderNum */
    private String orderNum;

    /** CustomerId */
    private String customerId;

    /** OrderStatus */
    private String orderStatus;

    /** OrderDate */
    private LocalDateTime orderDate;

    /** DeliveryDate */
    private LocalDateTime deliveryDate;

    /** Currency */
    private String currency;

    /** TaxRate */
    private Double taxRate;

    /** TotalQty */
    private Double totalQty;

    /** TotalAmount */
    private Double totalAmount;

    /** SourceOrderNum */
    private String sourceOrderNum;

    /** 实体 -> DTO（§13 字段映射） */
    public static SalesOrderDTO fromEntity(SoHeader e) {
        if (e == null) {
            return null;
        }
        SalesOrderDTO d = new SalesOrderDTO();
        d.setHeadId(e.getHeadId());
        d.setOrderNum(e.getOrderNum());
        d.setCustomerId(e.getCustomerId());
        d.setOrderStatus(e.getOrderStatus());
        d.setOrderDate(e.getOrderDate());
        d.setDeliveryDate(e.getDeliveryDate());
        d.setCurrency(e.getCurrency());
        d.setTaxRate(e.getTaxRate());
        d.setTotalQty(e.getTotalQty());
        d.setTotalAmount(e.getTotalAmount());
        d.setSourceOrderNum(e.getSourceOrderNum());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
