package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.Notice;
import com.easywing.platform.scm.system.service.NoticeService;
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
 * 消息通知 控制器（Task 89）
 * <p>
 * 发布/撤回/已读/批量已读，已读状态实时回显。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "消息通知")
public class NoticeController {

    private final NoticeService service;

    public NoticeController(NoticeService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "通知列表（可筛选发布状态）")
    public Result<PageResult<Notice>> list(PageQuery query,
                                           @RequestParam(required = false) Boolean published) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(published != null, Notice::getIsPublish, published)
                .orderByDesc(Notice::getPublishDate)
                .orderByDesc(Notice::getCreateDate);
        Page<Notice> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Notice> detail(@PathVariable Integer id) {
        Notice entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增通知（草稿）")
    public Result<Notice> create(@RequestBody Notice entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新（已发布需先撤回）")
    public Result<Notice> update(@PathVariable Integer id, @RequestBody Notice entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布通知")
    public Result<Void> publish(@PathVariable Integer id, @RequestParam(required = false) String user) {
        service.publish(id, user);
        return Result.ok();
    }

    @PostMapping("/{id}/recall")
    @Operation(summary = "撤回通知")
    public Result<Void> recall(@PathVariable Integer id) {
        service.recall(id);
        return Result.ok();
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "标记已读")
    public Result<Void> read(@PathVariable Integer id, @RequestParam(required = false) String user) {
        service.read(id, user);
        return Result.ok();
    }

    @PostMapping("/batch-read")
    @Operation(summary = "批量已读")
    public Result<Void> batchRead(@RequestBody List<Integer> ids,
                                  @RequestParam(required = false) String user) {
        service.batchRead(ids, user);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（仅草稿）")
    public Result<Void> delete(@PathVariable Integer id) {
        Notice exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在: " + id);
        }
        if (Boolean.TRUE.equals(exist.getIsPublish())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已发布通知不可删除，请先撤回");
        }
        service.removeById(id);
        return Result.ok();
    }
}
