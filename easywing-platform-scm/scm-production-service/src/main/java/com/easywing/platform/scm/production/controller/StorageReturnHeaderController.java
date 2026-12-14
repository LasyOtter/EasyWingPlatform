package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.StorageReturnHeader;
import com.easywing.platform.scm.production.service.StorageReturnHeaderService;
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
 * 退货入库 控制器（Task 53）
 * <p>
 * 状态机：DRAFT -> PENDING(提交) -> OUTBOUNDED(审核出库) -> COMPLETED(出库完成)。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/returns")
@Tag(name = "退货入库")
public class StorageReturnHeaderController {

    private final StorageReturnHeaderService service;

    public StorageReturnHeaderController(StorageReturnHeaderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<StorageReturnHeader>> list(PageQuery query) {
        LambdaQueryWrapper<StorageReturnHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StorageReturnHeader::getCreateDate);
        Page<StorageReturnHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<StorageReturnHeader> detail(@PathVariable String id) {
        StorageReturnHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货入库不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<StorageReturnHeader> create(@RequestBody StorageReturnHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<StorageReturnHeader> update(@PathVariable String id, @RequestBody StorageReturnHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货入库不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货入库不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交：DRAFT -> PENDING")
    public Result<Void> submit(@PathVariable String id) {
        service.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/audit")
    @Operation(summary = "审核通过：PENDING -> OUTBOUNDED（生成出库）")
    public Result<Void> audit(@PathVariable String id) {
        service.audit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/outbound")
    @Operation(summary = "出库完成：OUTBOUNDED -> COMPLETED")
    public Result<Void> outbound(@PathVariable String id) {
        service.outbound(id);
        return Result.ok();
    }
}
