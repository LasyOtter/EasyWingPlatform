package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.ReserveStorageHeader;
import com.easywing.platform.scm.production.entity.ReserveStorageLine;
import com.easywing.platform.scm.production.service.ReserveStorageHeaderService;
import com.easywing.platform.scm.production.service.ReserveStorageLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预留入库单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/reserve-storages")
@Tag(name = "预留入库单")
public class ReserveStorageHeaderController {

    private final ReserveStorageHeaderService service;
    private final ReserveStorageLineService lineService;

    public ReserveStorageHeaderController(ReserveStorageHeaderService service,
                                          ReserveStorageLineService lineService) {
        this.service = service;
        this.lineService = lineService;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ReserveStorageHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ReserveStorageHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ReserveStorageHeader::getCreateDate);
        Page<ReserveStorageHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ReserveStorageHeader> detail(@PathVariable String id) {
        ReserveStorageHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预留入库单不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "预留明细列表")
    public Result<List<ReserveStorageLine>> lines(@PathVariable String id) {
        List<ReserveStorageLine> lines = lineService.lambdaQuery()
                .eq(ReserveStorageLine::getHeadId, id)
                .list();
        return Result.ok(lines);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ReserveStorageHeader> create(@RequestBody ReserveStorageHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ReserveStorageHeader> update(@PathVariable String id,
                                                @RequestBody ReserveStorageHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预留入库单不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预留入库单不存在: " + id);
        lineService.lambdaUpdate().eq(ReserveStorageLine::getHeadId, id).remove();
        service.removeById(id);
        return Result.ok();
    }
}
