package com.easywing.platform.scm.system.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 数据库表浏览 控制器（移植自原 {@code Admin3/DbController}）
 * <p>
 * 原系统面向 SQL Server 的 {@code SYSOBJECTS} + 扩展属性（表说明）查询，
 * 这里改为 MySQL {@code information_schema}，并提供「表列表 / 表字段 / 表数据」三段。
 * <p>
 * <b>安全约束</b>：表名与列名无法参数化，必须做严格白名单校验——
 * 只允许 {@code [A-Za-z0-9_]} 且必须真实存在于 information_schema，
 * 否则拒绝，避免拼接注入。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/db")
@Tag(name = "数据库表浏览")
public class DbController {

    /** 合法标识符：字母/数字/下划线，1~64 位 */
    private static final Pattern IDENT = Pattern.compile("^[A-Za-z0-9_]{1,64}$");

    private final JdbcTemplate jdbcTemplate;

    public DbController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private void requireTable(String table) {
        if (!StringUtils.hasText(table) || !IDENT.matcher(table).matches()) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "表名不合法");
        }
        Integer n = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM information_schema.tables
                WHERE table_schema = DATABASE() AND table_name = ?
                """, Integer.class, table);
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "表不存在: " + table);
        }
    }

    /**
     * 表列表（原 {@code Index_Data}）：表名 + 表说明。
     */
    @GetMapping("/tables")
    @Operation(summary = "数据库表列表（含表说明）")
    public Result<List<Map<String, Object>>> tables(@RequestParam(required = false) String keyword) {
        if (StringUtils.hasText(keyword)) {
            String like = "%" + keyword + "%";
            return Result.ok(jdbcTemplate.queryForList("""
                    SELECT table_name AS tbName, table_comment AS tbDesc, table_rows AS tbRows
                    FROM information_schema.tables
                    WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'
                      AND (table_name LIKE ? OR table_comment LIKE ?)
                    ORDER BY table_name
                    """, like, like));
        }
        return Result.ok(jdbcTemplate.queryForList("""
                SELECT table_name AS tbName, table_comment AS tbDesc, table_rows AS tbRows
                FROM information_schema.tables
                WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'
                ORDER BY table_name
                """));
    }

    /**
     * 表字段（原 {@code TbField_Data}）。
     */
    @GetMapping("/tables/{table}/columns")
    @Operation(summary = "表字段列表")
    public Result<List<Map<String, Object>>> columns(
            @org.springframework.web.bind.annotation.PathVariable String table) {
        requireTable(table);
        return Result.ok(jdbcTemplate.queryForList("""
                SELECT column_name AS fieldName, column_type AS fieldType,
                       is_nullable AS nullable, column_key AS fieldKey,
                       column_default AS fieldDefault, column_comment AS fieldDesc
                FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = ?
                ORDER BY ordinal_position
                """, table));
    }

    /**
     * 表数据（原 {@code Tb_Data}）：只读分页浏览，最多 200 行。
     */
    @GetMapping("/tables/{table}/rows")
    @Operation(summary = "表数据浏览（只读，最多 200 行）")
    public Result<Map<String, Object>> rows(
            @org.springframework.web.bind.annotation.PathVariable String table,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        requireTable(table);
        int safeSize = size <= 0 ? 20 : Math.min(size, 200);
        int safePage = Math.max(page, 1);
        // 表名已过白名单 + 存在性校验，此处拼接安全
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM `" + table + "`", Long.class);
        List<Map<String, Object>> data = jdbcTemplate.queryForList(
                "SELECT * FROM `" + table + "` LIMIT ? OFFSET ?", safeSize, (safePage - 1) * safeSize);
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("table", table);
        out.put("total", total == null ? 0L : total);
        out.put("page", safePage);
        out.put("size", safeSize);
        out.put("records", data);
        return Result.ok(out);
    }
}
