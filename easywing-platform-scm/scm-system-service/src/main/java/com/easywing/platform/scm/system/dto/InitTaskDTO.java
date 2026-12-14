package com.easywing.platform.scm.system.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * InitTaskDTO（API 文档 §13，数据库表 `Sys_InitTask`）
 * <p>规划扩展表：仓内暂无实体/DDL，本类仅作 §13 camelCase 契约占位，补实体后在此加 fromEntity。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InitTaskDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** taskNum */
    private String taskNum;

    /** taskType */
    private String taskType;

    /** dataType */
    private String dataType;

    /** status */
    private String status;

    /** filePath */
    private String filePath;

    /** totalCount */
    private Integer totalCount;

    /** successCount */
    private Integer successCount;

    /** failCount */
    private Integer failCount;

    /** progress */
    private Double progress;

    /** errorDetail */
    private String errorDetail;

    /** importLogId */
    private String importLogId;
}
