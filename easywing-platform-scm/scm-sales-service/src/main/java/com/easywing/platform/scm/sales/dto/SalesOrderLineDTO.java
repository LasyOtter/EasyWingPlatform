package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.SoLine;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * SalesOrderLineDTO（API 文档 §13，数据库表 `SO_Line`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SalesOrderLineDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** LineId */
    private String lineId;

    /** HeadId */
    private String headId;

    /** ItemSkcId */
    private String itemSkcId;

    /** ItemSpu */
    private String itemSpu;

    /** ColorId */
    private String colorId;

    /** SizeId */
    private String sizeId;

    /** Qty */
    private Double qty;

    /** UnitPrice */
    private Double unitPrice;

    /** Amount */
    private Double amount;

    /** 实体 -> DTO（§13 字段映射） */
    public static SalesOrderLineDTO fromEntity(SoLine e) {
        if (e == null) {
            return null;
        }
        SalesOrderLineDTO d = new SalesOrderLineDTO();
        d.setLineId(e.getLineId());
        d.setHeadId(e.getHeadId());
        d.setItemSkcId(e.getItemSkcId());
        d.setItemSpu(e.getItemSpu());
        d.setColorId(e.getColorId());
        d.setSizeId(e.getSizeId());
        d.setQty(e.getQty());
        d.setUnitPrice(e.getUnitPrice());
        d.setAmount(e.getAmount());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
