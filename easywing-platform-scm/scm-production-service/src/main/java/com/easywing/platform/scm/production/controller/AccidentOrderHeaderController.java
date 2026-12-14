package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.AccidentOrderHeader;
import com.easywing.platform.scm.production.entity.AccidentOrderLine;
import com.easywing.platform.scm.production.service.AccidentOrderHeaderService;
import com.easywing.platform.scm.production.service.AccidentOrderLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 事故单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/accident-orders")
@Tag(name = "事故单")
@RequiredArgsConstructor
public class AccidentOrderHeaderController {

    private final AccidentOrderHeaderService service;
    private final AccidentOrderLineService lineService;

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<AccidentOrderHeader>> list(PageQuery query) {
        LambdaQueryWrapper<AccidentOrderHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AccidentOrderHeader::getCreateDate);
        Page<AccidentOrderHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<AccidentOrderHeader> detail(@PathVariable String id) {
        AccidentOrderHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "事故单不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "事故明细列表")
    public Result<List<AccidentOrderLine>> lines(@PathVariable String id) {
        return Result.ok(lineService.lambdaQuery()
                .eq(AccidentOrderLine::getHeadId, id).list());
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<AccidentOrderHeader> create(@RequestBody AccidentOrderHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<AccidentOrderHeader> update(@PathVariable String id,
                                               @RequestBody AccidentOrderHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "事故单不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "事故单不存在: " + id);
        lineService.lambdaUpdate().eq(AccidentOrderLine::getHeadId, id).remove();
        service.removeById(id);
        return Result.ok();
    }
}
