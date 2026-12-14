package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.OrderAllot;
import com.easywing.platform.scm.production.service.OrderAllotService;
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
 * 供应商订单分配 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/order-allots")
@Tag(name = "供应商订单分配")
public class OrderAllotController {

    private final OrderAllotService service;

    public OrderAllotController(OrderAllotService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<OrderAllot>> list(PageQuery query) {
        LambdaQueryWrapper<OrderAllot> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(OrderAllot::getCreateDate);
        Page<OrderAllot> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<OrderAllot> detail(@PathVariable String id) {
        OrderAllot entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商订单分配不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<OrderAllot> create(@RequestBody OrderAllot entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<OrderAllot> update(@PathVariable String id, @RequestBody OrderAllot entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商订单分配不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商订单分配不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/unconfirm")
    @Operation(summary = "供应商取消确认（仅生产中订单可取消）")
    public Result<Void> unconfirm(@PathVariable String id) {
        service.vdUnconfirm(id);
        return Result.ok();
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "供应商确认接单")
    public Result<Void> confirm(@PathVariable String id, @RequestBody(required = false) String confirmUser) {
        service.vdConfirm(id, confirmUser);
        return Result.ok();
    }

    @PostMapping("/{id}/print")
    @Operation(summary = "标记已打印")
    public Result<Void> print(@PathVariable String id, @RequestBody(required = false) String printUser) {
        service.printFlag(id, printUser);
        return Result.ok();
    }
}
