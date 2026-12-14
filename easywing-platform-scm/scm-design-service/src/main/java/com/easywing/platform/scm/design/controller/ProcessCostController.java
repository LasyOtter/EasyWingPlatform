package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.ProcessCost;
import com.easywing.platform.scm.design.service.ProcessCostService;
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
import org.springframework.util.StringUtils;

/**
 * 工艺成本 控制器（三套共用一张表，以 Category 区分）
 * <p>
 * 原系统三个页面 /cst/ProcessCost1（生产加工）、ProcessCost2（二次加工）、
 * ProcessCost3（ODM成本）共用同一实体与表，差异仅在 Category 与费用代码字母。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/process-costs")
@Tag(name = "ProcessCost")
public class ProcessCostController {

    private final ProcessCostService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public ProcessCostController(ProcessCostService service,
                                 org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ProcessCost>> list(PageQuery query) {
        LambdaQueryWrapper<ProcessCost> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            // 关键字兼按费用代码/加工类别模糊查
            wrapper.and(w -> w.like(ProcessCost::getOrderNum, query.getKeyword())
                    .or().like(ProcessCost::getProcessCategory, query.getKeyword())
                    .or().like(ProcessCost::getCategory, query.getKeyword()));
        }
        wrapper.orderByDesc(ProcessCost::getCreateDate);
        Page<ProcessCost> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ProcessCost> detail(@PathVariable String id) {
        ProcessCost entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ProcessCost不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ProcessCost> create(@RequestBody ProcessCost entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ProcessCost> update(@PathVariable String id, @RequestBody ProcessCost entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ProcessCost不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ProcessCost不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    // ==================== 按颜色批量新增（原 C2/C3 _Add 遍历颜色逐条插入） ====================

    /**
     * 按多个颜色批量新增成本行（原 C2/C3 行为：一个模板行 × N 个颜色，单事务）。
     */
    @PostMapping("/batch-by-colors")
    @Operation(summary = "按颜色批量新增（二次加工 / ODM成本）")
    public Result<java.util.Map<String, Object>> batchByColors(@RequestBody BatchByColorsRequest req) {
        int created = service.saveBatchByColors(req.template(), req.colorIds());
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("created", created);
        return Result.ok(out);
    }

    /** 批量新增请求体：template 为模板行，colorIds 为颜色列表 */
    public record BatchByColorsRequest(ProcessCost template, java.util.List<String> colorIds) {}

    // ==================== BOM 颜色候选（原 GetCombobox_DsBomColors / DsBomColor） ====================

    /**
     * 某设计在开发BOM中已做的颜色（原 {@code GetCombobox_DsBomColors}）。
     */
    @GetMapping("/bom-colors/dev")
    @Operation(summary = "设计在开发BOM中已做的颜色")
    public Result<java.util.List<java.util.Map<String, Object>>> devBomColors(
            @RequestParam(required = false) String dsId) {
        if (!StringUtils.hasText(dsId)) {
            return Result.ok(java.util.List.of());
        }
        return Result.ok(jdbcTemplate.queryForList("""
                SELECT DISTINCT h.ColorId AS colorId,
                                CONCAT(c.Name, '(', c.Code, ')') AS colorFullName
                FROM DS_DevBomHeader h
                LEFT JOIN BASE_Color c ON c.Id = h.ColorId
                WHERE h.DsId = ? AND h.ColorId IS NOT NULL
                """, dsId));
    }

    /**
     * 某设计在大货BOM中已做的颜色（原 {@code GetCombobox_DsBomColor}）。
     */
    @GetMapping("/bom-colors/item")
    @Operation(summary = "设计在大货BOM中已做的颜色")
    public Result<java.util.List<java.util.Map<String, Object>>> itemBomColors(
            @RequestParam(required = false) String dsId) {
        if (!StringUtils.hasText(dsId)) {
            return Result.ok(java.util.List.of());
        }
        return Result.ok(jdbcTemplate.queryForList("""
                SELECT DISTINCT sk.ColorId AS colorId,
                                CONCAT(c.Name, '(', c.Code, ')') AS colorFullName
                FROM DS_ItemBomHeader h
                JOIN DS_ItemSkc sk ON sk.Id = h.ItemSkcId
                LEFT JOIN BASE_Color c ON c.Id = sk.ColorId
                WHERE sk.DsId = ? AND sk.ColorId IS NOT NULL
                """, dsId));
    }
}
