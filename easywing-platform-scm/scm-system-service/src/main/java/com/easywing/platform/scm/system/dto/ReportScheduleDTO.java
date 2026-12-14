package com.easywing.platform.scm.system.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * ReportScheduleDTO（API 文档 §13，数据库表 `Rpt_Schedule`）
 * <p>规划扩展表：仓内暂无实体/DDL，本类仅作 §13 camelCase 契约占位，补实体后在此加 fromEntity。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportScheduleDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** scheduleName */
    private String scheduleName;

    /** templateId */
    private String templateId;

    /** cycleType */
    private String cycleType;

    /** cycleConfig */
    private String cycleConfig;

    /** receiver */
    private String receiver;

    /** sendType */
    private String sendType;

    /** status */
    private String status;

    /** lastRunDate */
    private LocalDateTime lastRunDate;

    /** nextRunDate */
    private LocalDateTime nextRunDate;
}
