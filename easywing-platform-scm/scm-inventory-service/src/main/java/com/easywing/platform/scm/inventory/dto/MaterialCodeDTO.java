package com.easywing.platform.scm.inventory.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.inventory.entity.MaterielCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * MaterialCodeDTO（API 文档 §13，数据库表 `MTR_MaterielCode`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaterialCodeDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** MtrId */
    private String mtrId;

    /** ColorId */
    private String colorId;

    /** ItemName */
    private String itemName;

    /** DefaultVdMtrId */
    private String defaultVdMtrId;

    /** MtrOldCode */
    private String mtrOldCode;

    /** S_DevPrice */
    private Double s_DevPrice;

    /** 实体 -> DTO（§13 字段映射） */
    public static MaterialCodeDTO fromEntity(MaterielCode e) {
        if (e == null) {
            return null;
        }
        MaterialCodeDTO d = new MaterialCodeDTO();
        d.setId(e.getId());
        d.setMtrId(e.getMtrId());
        d.setColorId(e.getColorId());
        d.setItemName(e.getItemName());
        d.setDefaultVdMtrId(e.getDefaultVdMtrId());
        d.setMtrOldCode(e.getMtrOldCode());
        d.setS_DevPrice(e.getSDevPrice());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
