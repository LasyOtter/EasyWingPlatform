package com.easywing.platform.scm.item.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量导入结果
 * <p>
 * 含成功/失败统计与逐行错误明细（行号 + 错误原因）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class ImportResult {

    /** 总行数 */
    private int total;

    /** 成功数 */
    private int success;

    /** 失败数 */
    private int failed;

    /** 错误明细 */
    private List<ImportError> errors;

    public ImportResult(int total, int success, int failed, List<ImportError> errors) {
        this.total = total;
        this.success = success;
        this.failed = failed;
        this.errors = errors;
    }

    /**
     * 单行导入错误
     */
    public record ImportError(int row, String message) {
    }
}
