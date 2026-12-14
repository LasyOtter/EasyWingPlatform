package com.easywing.platform.scm.inventory.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * WarehouseDTO（API 文档 §13，数据库表 `MTR_Warehouse`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WarehouseDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** WarehouseCode */
    private String warehouseCode;

    /** WarehouseName */
    private String warehouseName;

    /** WarehouseCategory */
    private String warehouseCategory;

    /** Warehousemark */
    private String warehousemark;

    /** VdId */
    private String vdId;

    /** ParentId */
    private String parentId;

    /** IsEnabled */
    private Boolean isEnabled;

    /** 实体 -> DTO（§13 字段映射） */
    public static WarehouseDTO fromEntity(Warehouse e) {
        if (e == null) {
            return null;
        }
        WarehouseDTO d = new WarehouseDTO();
        d.setId(e.getId());
        d.setWarehouseCode(e.getWarehouseCode());
        d.setWarehouseName(e.getWarehouseName());
        d.setWarehouseCategory(e.getWarehouseCategory());
        d.setWarehousemark(e.getWarehousemark());
        d.setVdId(e.getVdId());
        d.setParentId(e.getParentId());
        d.setIsEnabled(e.getIsEnabled());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
