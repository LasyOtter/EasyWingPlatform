package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.CustomerContact;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * CustomerContactDTO（API 文档 §13，数据库表 `CustomerContact`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerContactDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** CustomerId */
    private String customerId;

    /** ContactName */
    private String contactName;

    /** Position */
    private String position;

    /** Phone */
    private String phone;

    /** Email */
    private String email;

    /** IsDefault */
    private Boolean isDefault;

    /** 实体 -> DTO（§13 字段映射） */
    public static CustomerContactDTO fromEntity(CustomerContact e) {
        if (e == null) {
            return null;
        }
        CustomerContactDTO d = new CustomerContactDTO();
        d.setId(e.getId());
        d.setCustomerId(e.getCustomerId());
        d.setContactName(e.getContactName());
        d.setPosition(e.getPosition());
        d.setPhone(e.getPhone());
        d.setEmail(e.getEmail());
        d.setIsDefault(e.getIsDefault());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
