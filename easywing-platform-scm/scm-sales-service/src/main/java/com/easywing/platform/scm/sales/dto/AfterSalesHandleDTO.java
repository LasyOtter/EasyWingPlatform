package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.AfterSalesHandle;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * AfterSalesHandleDTO（API 文档 §13，数据库表 `AfterSalesHandle`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AfterSalesHandleDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** AfterSalesId */
    private String afterSalesId;

    /** HandleContent */
    private String handleContent;

    /** HandleUserId */
    private String handleUserId;

    /** HandleTime */
    private LocalDateTime handleTime;

    /** 实体 -> DTO（§13 字段映射） */
    public static AfterSalesHandleDTO fromEntity(AfterSalesHandle e) {
        if (e == null) {
            return null;
        }
        AfterSalesHandleDTO d = new AfterSalesHandleDTO();
        d.setId(e.getId());
        d.setAfterSalesId(e.getAfterSalesId());
        d.setHandleContent(e.getHandleContent());
        d.setHandleUserId(e.getHandleUserId());
        d.setHandleTime(e.getHandleTime());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
