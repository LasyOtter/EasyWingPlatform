package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.CutOrder;
import com.easywing.platform.scm.production.service.CutOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 裁剪单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/cut-orders")
@Tag(name = "裁剪单")
public class CutOrderController {

    private final CutOrderService service;

    public CutOrderController(CutOrderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<CutOrder>> list(PageQuery query) {
        LambdaQueryWrapper<CutOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(CutOrder::getCreateDate);
        Page<CutOrder> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<CutOrder> detail(@PathVariable String id) {
        CutOrder entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "裁剪单不存在: " + id);
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<CutOrder> create(@RequestBody CutOrder entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<CutOrder> update(@PathVariable String id, @RequestBody CutOrder entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "裁剪单不存在: " + id);
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "裁剪单不存在: " + id);
        service.removeById(id);
        return Result.ok();
    }
}
