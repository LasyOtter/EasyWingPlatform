package com.easywing.platform.scm.sales.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.sales.entity.AfterSales;
import com.easywing.platform.scm.sales.service.AfterSalesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 售后服务 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/after-sales")
@Tag(name = "售后服务")
public class AfterSalesController {

    private final AfterSalesService service;

    public AfterSalesController(AfterSalesService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<AfterSales>> list(PageQuery query) {
        LambdaQueryWrapper<AfterSales> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AfterSales::getCreateDate);
        Page<AfterSales> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<AfterSales> detail(@PathVariable String id) {
        AfterSales entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "售后服务不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<AfterSales> create(@RequestBody AfterSales entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<AfterSales> update(@PathVariable String id, @RequestBody AfterSales entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "售后服务不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "售后服务不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "受理：PENDING -> PROCESSING")
    public Result<Void> accept(@PathVariable String id) {
        service.accept(id);
        return Result.ok();
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "关闭：PROCESSING -> CLOSED（责任方与结论必填）")
    public Result<Void> close(@PathVariable String id, @RequestBody CloseRequest request) {
        service.close(id, request.responsibleParty(), request.conclusion());
        return Result.ok();
    }

    /** 关闭请求体 */
    record CloseRequest(String responsibleParty, String conclusion) {}
}
