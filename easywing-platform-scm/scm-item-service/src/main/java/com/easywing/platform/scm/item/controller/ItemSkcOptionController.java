package com.easywing.platform.scm.item.controller;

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

/**
 * 商品表单选项 控制器（原系统 `DS/ItemSkc/GetCombobox_DsBomColor`）
 * <p>
 * 商品归属设计（DsId）与颜色（ColorId）是**级联选择**：先选设计，再选该设计下
 * 开发 BOM 已配置的颜色。原系统表单中这两个字段是隐藏域，由选择动作回填。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/items/options")
@Tag(name = "商品表单选项")
public class ItemSkcOptionController {

    private final JdbcTemplate jdbcTemplate;

    public ItemSkcOptionController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 某设计下开发 BOM 已做的颜色（去重）。
     * <p>原 SQL：{@code SELECT DISTINCT ColorId, F_BASE_ColorInfo(ColorId,3) FROM DS_DevBomHeader WHERE DsId=?}
     * <br>MySQL 版改为 JOIN BASE_Color 拼接名称，避免依赖自定义函数。
     */
    @GetMapping("/bom-colors")
    @Operation(summary = "设计下 BOM 颜色候选（ColorId + 名称）")
    public Result<List<Map<String, Object>>> bomColors(@RequestParam String dsId) {
        if (!StringUtils.hasText(dsId)) {
            return Result.ok(List.of());
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT DISTINCT h.ColorId AS colorId,
                                CONCAT(c.Name, '(', c.Code, ')') AS colorFullName
                FROM DS_DevBomHeader h
                LEFT JOIN BASE_Color c ON c.Id = h.ColorId
                WHERE h.DsId = ?
                  AND h.ColorId IS NOT NULL
                """, dsId);
        return Result.ok(rows);
    }
}
