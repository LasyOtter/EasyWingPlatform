package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.Customer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * CustomerDTO（API 文档 §13，数据库表 `Customer`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** CustomerCode */
    private String customerCode;

    /** CustomerName */
    private String customerName;

    /** CustomerType */
    private String customerType;

    /** IsEnabled */
    private Boolean isEnabled;

    /** CreditLimit */
    private Double creditLimit;

    /** Region */
    private String region;

    /** Address */
    private String address;

    /** OwnerUserId */
    private String ownerUserId;

    /** OrgId */
    private Integer orgId;

    /** 实体 -> DTO（§13 字段映射） */
    public static CustomerDTO fromEntity(Customer e) {
        if (e == null) {
            return null;
        }
        CustomerDTO d = new CustomerDTO();
        d.setId(e.getId());
        d.setCustomerCode(e.getCustomerCode());
        d.setCustomerName(e.getCustomerName());
        d.setCustomerType(e.getCustomerType());
        d.setIsEnabled(e.getIsEnabled());
        d.setCreditLimit(e.getCreditLimit());
        d.setRegion(e.getRegion());
        d.setAddress(e.getAddress());
        d.setOwnerUserId(e.getOwnerUserId());
        d.setOrgId(e.getOrgId());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
