package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.Exception;
import com.easywing.platform.scm.production.service.ExceptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 生产异常 控制器（PDC_Exception）
 * <p>
 * 状态机 exceptionStatus：PENDING（待处理）→ PROCESSING（处理中）→ COMPLETED（已完成）；
 * 处理需登记处理措施（exceptionManage1），完成后记录完成人/时间。
 * 供库存服务 /api/v1/inventory/exceptions 跨服务 Feign 调用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/exceptions")
@Tag(name = "生产异常")
public class ExceptionController {

    public static final String PENDING = "PENDING";
    public static final String PROCESSING = "PROCESSING";
    public static final String COMPLETED = "COMPLETED";

    private final ExceptionService service;

    public ExceptionController(ExceptionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "异常列表（按状态筛选）")
    public Result<PageResult<Exception>> list(PageQuery query,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Exception> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(status), Exception::getExceptionStatus, status)
                .orderByDesc(Exception::getExceptionDate);
        Page<Exception> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "异常详情")
    public Result<Exception> detail(@PathVariable String id) {
        Exception entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "异常记录不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "登记异常（默认待处理）")
    public Result<Exception> create(@RequestBody Exception entity) {
        entity.setId(null);
        if (!StringUtils.hasText(entity.getExceptionStatus())) {
            entity.setExceptionStatus(PENDING);
        }
        if (entity.getExceptionDate() == null) {
            entity.setExceptionDate(LocalDateTime.now());
        }
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新（已完成锁定）")
    public Result<Exception> update(@PathVariable String id, @RequestBody Exception entity) {
        Exception exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "异常记录不存在: " + id);
        }
        if (COMPLETED.equals(exist.getExceptionStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成异常不可修改");
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}/handle")
    @Operation(summary = "处理异常（待处理 -> 处理中，处理措施必填）")
    public Result<Void> handle(@PathVariable String id, @RequestBody HandleRequest request) {
        Exception exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "异常记录不存在: " + id);
        }
        if (!PENDING.equals(exist.getExceptionStatus()) && !PROCESSING.equals(exist.getExceptionStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待处理/处理中异常可登记处理措施");
        }
        if (!StringUtils.hasText(request.manage())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "处理措施必填");
        }
        service.lambdaUpdate().eq(Exception::getId, id)
                .set(Exception::getExceptionStatus, PROCESSING)
                .set(Exception::getExceptionManage1, request.manage())
                .update();
        return Result.ok();
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成处理（处理中 -> 已完成）")
    public Result<Void> complete(@PathVariable String id, @RequestParam(required = false) String user) {
        Exception exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "异常记录不存在: " + id);
        }
        if (!PROCESSING.equals(exist.getExceptionStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅处理中异常可完成");
        }
        service.lambdaUpdate().eq(Exception::getId, id)
                .set(Exception::getExceptionStatus, COMPLETED)
                .set(Exception::getCompleteUser, StringUtils.hasText(user) ? user : "system")
                .set(Exception::getCompleteDate, LocalDateTime.now())
                .update();
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（已完成锁定）")
    public Result<Void> delete(@PathVariable String id) {
        Exception exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "异常记录不存在: " + id);
        }
        if (COMPLETED.equals(exist.getExceptionStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成异常不可删除");
        }
        service.removeById(id);
        return Result.ok();
    }

    /** 处理请求体 */
    record HandleRequest(String manage) {}
}
