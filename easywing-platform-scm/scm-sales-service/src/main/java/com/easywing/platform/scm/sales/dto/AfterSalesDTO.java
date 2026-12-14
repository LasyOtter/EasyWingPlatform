package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.AfterSales;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * AfterSalesDTO（API 文档 §13，数据库表 `AfterSales`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AfterSalesDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** AfterSalesNum */
    private String afterSalesNum;

    /** OrderId */
    private String orderId;

    /** ExceptionType */
    private String exceptionType;

    /** Status */
    private String status;

    /** ResponsibleParty */
    private String responsibleParty;

    /** Conclusion */
    private String conclusion;

    /** ApplyUserId */
    private String applyUserId;

    /** ApplyDate */
    private LocalDateTime applyDate;

    /** CloseDate */
    private LocalDateTime closeDate;

    /** 实体 -> DTO（§13 字段映射） */
    public static AfterSalesDTO fromEntity(AfterSales e) {
        if (e == null) {
            return null;
        }
        AfterSalesDTO d = new AfterSalesDTO();
        d.setId(e.getId());
        d.setAfterSalesNum(e.getAfterSalesNum());
        d.setOrderId(e.getOrderId());
        d.setExceptionType(e.getExceptionType());
        d.setStatus(e.getStatus());
        d.setResponsibleParty(e.getResponsibleParty());
        d.setConclusion(e.getConclusion());
        d.setApplyUserId(e.getApplyUserId());
        d.setApplyDate(e.getApplyDate());
        d.setCloseDate(e.getCloseDate());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
