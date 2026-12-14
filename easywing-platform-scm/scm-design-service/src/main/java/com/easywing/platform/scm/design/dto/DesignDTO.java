package com.easywing.platform.scm.design.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.design.entity.Design;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * DesignDTO（API 文档 §13，数据库表 `DS_Design`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DesignDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** DesignCode */
    private String designCode;

    /** BrandCode */
    private String brandCode;

    /** DesignYear */
    private Integer designYear;

    /** DesignSeason */
    private String designSeason;

    /** Designer */
    private String designer;

    /** DsTargetCost */
    private Double dsTargetCost;

    /** Band */
    private String band;

    /** Merchandiser */
    private String merchandiser;

    /** ProductStyle */
    private String productStyle;

    /** SizeGroup */
    private String sizeGroup;

    /** DesignImagePath */
    private String designImagePath;

    /** 实体 -> DTO（§13 字段映射） */
    public static DesignDTO fromEntity(Design e) {
        if (e == null) {
            return null;
        }
        DesignDTO d = new DesignDTO();
        d.setId(e.getId());
        d.setDesignCode(e.getDesignCode());
        d.setBrandCode(e.getBrandCode());
        d.setDesignYear(e.getDesignYear());
        d.setDesignSeason(e.getDesignSeason());
        d.setDesigner(e.getDesigner());
        d.setDsTargetCost(e.getDsTargetCost());
        d.setBand(e.getBandName());
        d.setMerchandiser(e.getMerchandiser());
        d.setProductStyle(e.getProductStyle());
        d.setSizeGroup(e.getSizeGroup());
        d.setDesignImagePath(e.getDesignImagePath());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
