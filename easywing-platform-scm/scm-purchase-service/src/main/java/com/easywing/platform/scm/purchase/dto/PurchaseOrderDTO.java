package com.easywing.platform.scm.purchase.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.purchase.entity.MaterielHeader;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * PurchaseOrderDTO（API 文档 §13，数据库表 `PO_MaterielHeader`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PurchaseOrderDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** HeadId */
    private String headId;

    /** OrderNum */
    private String orderNum;

    /** VdId */
    private String vdId;

    /** DsId */
    private String dsId;

    /** OrderStatus */
    private String orderStatus;

    /** 实体 -> DTO（§13 字段映射） */
    public static PurchaseOrderDTO fromEntity(MaterielHeader e) {
        if (e == null) {
            return null;
        }
        PurchaseOrderDTO d = new PurchaseOrderDTO();
        d.setHeadId(e.getHeadId());
        d.setOrderNum(e.getOrderNum());
        d.setVdId(e.getVdId());
        d.setDsId(e.getDsId());
        d.setOrderStatus(e.getOrderStatus());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
