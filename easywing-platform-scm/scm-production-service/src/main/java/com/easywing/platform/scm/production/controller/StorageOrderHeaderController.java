package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.StorageOrderHeader;
import com.easywing.platform.scm.production.entity.StorageOrderLine;
import com.easywing.platform.scm.production.service.StorageOrderHeaderService;
import com.easywing.platform.scm.production.service.StorageOrderLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 入库单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/storage-orders")
@Tag(name = "入库单")
public class StorageOrderHeaderController {

    private final StorageOrderHeaderService service;
    private final StorageOrderLineService lineService;

    public StorageOrderHeaderController(StorageOrderHeaderService service,
                                        StorageOrderLineService lineService) {
        this.service = service;
        this.lineService = lineService;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<StorageOrderHeader>> list(PageQuery query) {
        LambdaQueryWrapper<StorageOrderHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StorageOrderHeader::getCreateDate);
        Page<StorageOrderHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<StorageOrderHeader> detail(@PathVariable String id) {
        StorageOrderHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库单不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "入库明细列表")
    public Result<List<StorageOrderLine>> lines(@PathVariable String id) {
        List<StorageOrderLine> lines = lineService.lambdaQuery()
                .eq(StorageOrderLine::getHeadId, id)
                .list();
        return Result.ok(lines);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<StorageOrderHeader> create(@RequestBody StorageOrderHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<StorageOrderHeader> update(@PathVariable String id,
                                              @RequestBody StorageOrderHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库单不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库单不存在: " + id);
        // 级联删除明细
        lineService.lambdaUpdate().eq(StorageOrderLine::getHeadId, id).remove();
        service.removeById(id);
        return Result.ok();
    }
}
