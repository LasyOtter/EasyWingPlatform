package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.base.entity.StyleType;
import com.easywing.platform.scm.base.service.StyleTypeService;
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

import java.util.List;

/**
 * 款式类型 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/style-types")
@Tag(name = "款式类型")
public class StyleTypeController {

    private final StyleTypeService service;

    public StyleTypeController(StyleTypeService service) {
        this.service = service;
    }

    @GetMapping("/tree")
    @Operation(summary = "分类树（按排序值升序，前端按父级组装层级）")
    public Result<List<StyleType>> tree() {
        return Result.ok(service.tree());
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<StyleType>> list(PageQuery query) {
        LambdaQueryWrapper<StyleType> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StyleType::getCreateDate);
        Page<StyleType> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<StyleType> detail(@PathVariable String id) {
        StyleType entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "款式类型不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<StyleType> create(@RequestBody StyleType entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<StyleType> update(@PathVariable String id, @RequestBody StyleType entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "款式类型不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "款式类型不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "启用/停用（停用时校验存在关联设计档案则禁止，Task 22）")
    public Result<Void> setStatus(@PathVariable String id, @RequestParam boolean enabled) {
        service.setStatus(id, enabled);
        return Result.ok();
    }
}
