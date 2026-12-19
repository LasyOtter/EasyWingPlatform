package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.HelpDoc;
import com.easywing.platform.scm.system.service.HelpDocService;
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
 * HelpDoc 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/help-docs")
@Tag(name = "HelpDoc")
public class HelpDocController {

    private final HelpDocService service;

    public HelpDocController(HelpDocService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<HelpDoc>> list(PageQuery query) {
        LambdaQueryWrapper<HelpDoc> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(HelpDoc::getCreateDate);
        Page<HelpDoc> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<HelpDoc> detail(@PathVariable String id) {
        HelpDoc entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "HelpDoc不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<HelpDoc> create(@RequestBody HelpDoc entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<HelpDoc> update(@PathVariable String id, @RequestBody HelpDoc entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "HelpDoc不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "HelpDoc不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    /**
     * 发布/下架帮助文档（原 {@code User/Doc/SetStatus}）。
     */
    @PutMapping("/{id}/publish")
    @Operation(summary = "发布或下架（publish=true 发布，false 下架）")
    public Result<Void> publish(@PathVariable String id, @RequestParam boolean publish) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "帮助文档不存在: " + id);
        }
        service.publish(id, publish);
        return Result.ok();
    }

    /**
     * 记录一次文档查看（原 {@code User/Doc/DocInfo} 浏览计数）。
     */
    @PostMapping("/{id}/view")
    @Operation(summary = "记录文档查看次数")
    public Result<Void> view(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "帮助文档不存在: " + id);
        }
        service.recordView(id);
        return Result.ok();
    }
}
