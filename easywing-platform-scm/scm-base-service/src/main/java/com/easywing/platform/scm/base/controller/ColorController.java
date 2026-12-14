package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.base.entity.Color;
import com.easywing.platform.scm.base.service.ColorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 颜色字典 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/colors")
@Tag(name = "颜色字典")
public class ColorController {

    private final ColorService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public ColorController(ColorService service,
                           org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<Color>> list(PageQuery query) {
        LambdaQueryWrapper<Color> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Color::getCreateDate);
        Page<Color> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Color> detail(@PathVariable String id) {
        Color entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "颜色字典不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<Color> create(@RequestBody Color entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<Color> update(@PathVariable String id, @RequestBody Color entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "颜色字典不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "颜色字典不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    // ==================== 颜色分类（原 PO/ColorCategory） ====================

    /**
     * 颜色分类列表（原 {@code PO/ColorCategory/Index_Data}）。
     * <p>原 SQL 只取 {@code IsEnabled = 1} 的颜色，并把空的
     * {@code PoColorCategory} 显示为「空」（原 {@code IsPoColorCategory} 计算列）。
     */
    @GetMapping("/po-categories")
    @Operation(summary = "颜色分类列表（仅启用颜色，空分类显示为「空」）")
    public Result<java.util.List<java.util.Map<String, Object>>> poCategories(
            @RequestParam(required = false) String keyword) {
        String sql = """
                SELECT c.Id AS id,
                       CONCAT(IFNULL(c.Code,''), IFNULL(c.Name,'')) AS nameCode,
                       c.Name AS name,
                       c.Code AS code,
                       c.IsEnabled AS isEnabled,
                       c.PoColorCategory AS poColorCategory,
                       c.PoRemark AS poRemark,
                       c.PoCreateBy AS poCreateBy,
                       c.PoCreateDate AS poCreateDate,
                       c.PoModifyBy AS poModifyBy,
                       c.PoModifyDate AS poModifyDate
                FROM BASE_Color c
                WHERE c.IsEnabled = 1
                """;
        java.util.List<java.util.Map<String, Object>> rows;
        if (org.springframework.util.StringUtils.hasText(keyword)) {
            String like = "%" + keyword + "%";
            rows = jdbcTemplate.queryForList(sql + " AND (c.Name LIKE ? OR c.Code LIKE ?) ORDER BY c.RankNo",
                    like, like);
        } else {
            rows = jdbcTemplate.queryForList(sql + " ORDER BY c.RankNo");
        }
        // 原系统的 IsPoColorCategory 计算列：空值显示「空」
        for (java.util.Map<String, Object> r : rows) {
            Object v = r.get("poColorCategory");
            r.put("isPoColorCategory", v == null || String.valueOf(v).isBlank() ? "空" : v);
        }
        return Result.ok(rows);
    }

    /**
     * 更新颜色分类（原 {@code PO/ColorCategory/Index_Edit}）。
     * <p>原规则：只更新采购分类与备注，并分别记录首次创建人/时间与修改人/时间。
     */
    @PutMapping("/{id}/po-category")
    @Operation(summary = "更新颜色分类（采购分类 + 采购备注）")
    public Result<Void> updatePoCategory(@PathVariable String id, @RequestBody PoCategoryRequest req) {
        service.updatePoCategory(id, req.poColorCategory(), req.poRemark());
        return Result.ok();
    }

    /** 颜色分类更新请求体 */
    public record PoCategoryRequest(String poColorCategory, String poRemark) {}
}
