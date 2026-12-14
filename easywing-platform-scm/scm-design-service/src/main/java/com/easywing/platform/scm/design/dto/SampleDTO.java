package com.easywing.platform.scm.design.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.design.entity.Sample;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * SampleDTO（API 文档 §13，数据库表 `DS_Sample`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SampleDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** SampleNo */
    private String sampleNo;

    /** SampleSource */
    private String sampleSource;

    /** SampleCategory */
    private String sampleCategory;

    /** SampleOrderId */
    private String sampleOrderId;

    /** DesignCode */
    private String designCode;

    /** ColorId */
    private String colorId;

    /** SampleStatus */
    private Integer sampleStatus;

    /** 实体 -> DTO（§13 字段映射） */
    public static SampleDTO fromEntity(Sample e) {
        if (e == null) {
            return null;
        }
        SampleDTO d = new SampleDTO();
        d.setId(e.getId());
        d.setSampleNo(e.getSampleNo());
        d.setSampleSource(e.getSampleSource());
        d.setSampleCategory(e.getSampleCategory());
        d.setSampleOrderId(e.getSampleOrderId());
        d.setDesignCode(e.getDesignCode());
        d.setColorId(e.getColorId());
        d.setSampleStatus(e.getSampleStatus());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
