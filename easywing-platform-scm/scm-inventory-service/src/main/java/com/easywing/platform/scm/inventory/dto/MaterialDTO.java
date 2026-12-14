package com.easywing.platform.scm.inventory.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.inventory.entity.Materiel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * MaterialDTO（API 文档 §13，数据库表 `MTR_Materiel`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaterialDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** MtrCode */
    private String mtrCode;

    /** MtrName */
    private String mtrName;

    /** MtrUnit */
    private String mtrUnit;

    /** MtrStandard */
    private String mtrStandard;

    /** MtrCategory */
    private String mtrCategory;

    /** MtrType1 */
    private String mtrType1;

    /** MtrWidth */
    private Double mtrWidth;

    /** Developer */
    private String developer;

    /** Buyer */
    private String buyer;

    /** Year */
    private String year;

    /** Season */
    private String season;

    /** 实体 -> DTO（§13 字段映射） */
    public static MaterialDTO fromEntity(Materiel e) {
        if (e == null) {
            return null;
        }
        MaterialDTO d = new MaterialDTO();
        d.setId(e.getId());
        d.setMtrCode(e.getMtrCode());
        d.setMtrName(e.getMtrName());
        d.setMtrUnit(e.getMtrUnit());
        d.setMtrStandard(e.getMtrStandard());
        d.setMtrCategory(e.getMtrCategory());
        d.setMtrType1(e.getMtrType1());
        d.setMtrWidth(e.getMtrWidth());
        d.setDeveloper(e.getDeveloper());
        d.setBuyer(e.getBuyer());
        d.setYear(e.getYear());
        d.setSeason(e.getSeason());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
