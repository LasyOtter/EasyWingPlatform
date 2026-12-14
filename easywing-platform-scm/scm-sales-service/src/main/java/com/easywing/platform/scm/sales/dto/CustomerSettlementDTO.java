package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.CustomerSettlement;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * CustomerSettlementDTO（API 文档 §13，数据库表 `CustomerSettlement`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerSettlementDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** CustomerId */
    private String customerId;

    /** CreditDays */
    private Integer creditDays;

    /** Currency */
    private String currency;

    /** TaxRate */
    private Double taxRate;

    /** SettlementType */
    private String settlementType;

    /** BankName */
    private String bankName;

    /** BankAccount */
    private String bankAccount;

    /** 实体 -> DTO（§13 字段映射） */
    public static CustomerSettlementDTO fromEntity(CustomerSettlement e) {
        if (e == null) {
            return null;
        }
        CustomerSettlementDTO d = new CustomerSettlementDTO();
        d.setId(e.getId());
        d.setCustomerId(e.getCustomerId());
        d.setCreditDays(e.getCreditDays());
        d.setCurrency(e.getCurrency());
        d.setTaxRate(e.getTaxRate());
        d.setSettlementType(e.getSettlementType());
        d.setBankName(e.getBankName());
        d.setBankAccount(e.getBankAccount());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
