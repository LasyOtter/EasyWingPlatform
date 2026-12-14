package com.easywing.platform.scm.inventory.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.inventory.entity.Inventory;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * InventoryDTO（API 文档 §13，数据库表 `MTR_Inventory`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** WarehouseLocationId */
    private String warehouseLocationId;

    /** MtrCodeId */
    private String mtrCodeId;

    /** LotNumber */
    private String lotNumber;

    /** Quantity */
    private Double quantity;

    /** 实体 -> DTO（§13 字段映射） */
    public static InventoryDTO fromEntity(Inventory e) {
        if (e == null) {
            return null;
        }
        InventoryDTO d = new InventoryDTO();
        d.setId(e.getId());
        d.setWarehouseLocationId(e.getWarehouseLocationId());
        d.setMtrCodeId(e.getMtrCodeId());
        d.setLotNumber(e.getLotNumber());
        d.setQuantity(e.getQuantity());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
