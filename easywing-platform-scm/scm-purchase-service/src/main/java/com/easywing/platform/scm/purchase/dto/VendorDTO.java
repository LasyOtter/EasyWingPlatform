package com.easywing.platform.scm.purchase.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.purchase.entity.Vendor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * VendorDTO（API 文档 §13，数据库表 `VD_Vendor`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VendorDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** VdCodeOld */
    private String vdCodeOld;

    /** VdName */
    private String vdName;

    /** VdShortName */
    private String vdShortName;

    /** VdCnName */
    private String vdCnName;

    /** VdType */
    private String vdType;

    /** VdCategory */
    private String vdCategory;

    /** VdGrade */
    private String vdGrade;

    /** ProvinceId */
    private Integer provinceId;

    /** CityId */
    private Integer cityId;

    /** MobilePhone */
    private String mobilePhone;

    /** Phone */
    private String phone;

    /** Buyer */
    private String buyer;

    /** Merchandiser */
    private String merchandiser;

    /** Developer */
    private String developer;

    /** 实体 -> DTO（§13 字段映射） */
    public static VendorDTO fromEntity(Vendor e) {
        if (e == null) {
            return null;
        }
        VendorDTO d = new VendorDTO();
        d.setId(e.getId());
        d.setVdCodeOld(e.getVdCodeOld());
        d.setVdName(e.getVdName());
        d.setVdShortName(e.getVdShortName());
        d.setVdCnName(e.getVdCnName());
        d.setVdType(e.getVdType());
        d.setVdCategory(e.getVdCategory());
        d.setVdGrade(e.getVdGrade());
        d.setProvinceId(e.getProvinceId());
        d.setCityId(e.getCityId());
        d.setMobilePhone(e.getMobilePhone());
        d.setPhone(e.getPhone());
        d.setBuyer(e.getBuyer());
        d.setMerchandiser(e.getMerchandiser());
        d.setDeveloper(e.getDeveloper());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
