package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.StorageQualityCheckHeader;
import com.easywing.platform.scm.purchase.service.StorageQualityCheckHeaderService;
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
 * 采购质检单 控制器（Task 52）
 * <p>
 * 状态机：PENDING -> CHECKING(开始质检) -> PASSED/FAILED(提交判定，锁定)。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/quality-checks")
@Tag(name = "采购质检")
public class StorageQualityCheckHeaderController {

    private final StorageQualityCheckHeaderService service;

    public StorageQualityCheckHeaderController(StorageQualityCheckHeaderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<StorageQualityCheckHeader>> list(PageQuery query) {
        LambdaQueryWrapper<StorageQualityCheckHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StorageQualityCheckHeader::getCreateDate);
        Page<StorageQualityCheckHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<StorageQualityCheckHeader> detail(@PathVariable String id) {
        StorageQualityCheckHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购质检单不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<StorageQualityCheckHeader> create(@RequestBody StorageQualityCheckHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<StorageQualityCheckHeader> update(
            @PathVariable String id, @RequestBody StorageQualityCheckHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购质检单不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购质检单不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/start-check")
    @Operation(summary = "开始质检：PENDING -> CHECKING")
    public Result<Void> startCheck(@PathVariable String id) {
        service.startCheck(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit-result")
    @Operation(summary = "提交判定：全部PASS=合格，任一FAIL=不合格；提交后锁定")
    public Result<Void> submitResult(@PathVariable String id) {
        service.submitResult(id);
        return Result.ok();
    }
}
