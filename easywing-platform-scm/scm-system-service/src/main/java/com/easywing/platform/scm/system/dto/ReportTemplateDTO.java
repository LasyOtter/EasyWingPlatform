package com.easywing.platform.scm.system.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * ReportTemplateDTO（API 文档 §13，数据库表 `Rpt_Template`）
 * <p>规划扩展表：仓内暂无实体/DDL，本类仅作 §13 camelCase 契约占位，补实体后在此加 fromEntity。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportTemplateDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** templateCode */
    private String templateCode;

    /** templateName */
    private String templateName;

    /** reportType */
    private String reportType;

    /** dataSource */
    private String dataSource;

    /** fieldConfig */
    private String fieldConfig;

    /** status */
    private String status;
}
