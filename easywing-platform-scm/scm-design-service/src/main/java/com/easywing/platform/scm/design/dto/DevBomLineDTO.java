package com.easywing.platform.scm.design.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.design.entity.DevBomLine;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * DevBomLineDTO（API 文档 §13，数据库表 `DS_DevBomLine`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DevBomLineDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** LineId */
    private String lineId;

    /** HeadId */
    private String headId;

    /** MtrCodeId */
    private String mtrCodeId;

    /** VdMtrId */
    private String vdMtrId;

    /** UsePart */
    private String usePart;

    /** UseNum */
    private Double useNum;

    /** Wastage */
    private Double wastage;

    /** MtrCatagory */
    private String mtrCatagory;

    /** 实体 -> DTO（§13 字段映射） */
    public static DevBomLineDTO fromEntity(DevBomLine e) {
        if (e == null) {
            return null;
        }
        DevBomLineDTO d = new DevBomLineDTO();
        d.setLineId(e.getLineId());
        d.setHeadId(e.getHeadId());
        d.setMtrCodeId(e.getMtrCodeId());
        d.setVdMtrId(e.getVdMtrId());
        d.setUsePart(e.getUsePart());
        d.setUseNum(e.getUseNum());
        d.setWastage(e.getWastage());
        d.setMtrCatagory(e.getMtrCatagory());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
