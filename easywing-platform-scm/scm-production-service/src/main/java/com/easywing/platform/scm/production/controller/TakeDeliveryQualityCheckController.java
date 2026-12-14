package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.TakeDeliveryQualityCheck;
import com.easywing.platform.scm.production.service.TakeDeliveryQualityCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 送货质检 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/delivery-quality-checks")
@Tag(name = "送货质检")
public class TakeDeliveryQualityCheckController {

    private final TakeDeliveryQualityCheckService service;

    public TakeDeliveryQualityCheckController(TakeDeliveryQualityCheckService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<TakeDeliveryQualityCheck>> list(PageQuery query) {
        LambdaQueryWrapper<TakeDeliveryQualityCheck> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TakeDeliveryQualityCheck::getCreateDate);
        Page<TakeDeliveryQualityCheck> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/by-delivery/{deliveryId}")
    @Operation(summary = "按送货单查质检记录")
    public Result<List<TakeDeliveryQualityCheck>> byDelivery(@PathVariable String deliveryId) {
        List<TakeDeliveryQualityCheck> list = service.lambdaQuery()
                .eq(TakeDeliveryQualityCheck::getPdcTakeDeliveryId, deliveryId)
                .list();
        return Result.ok(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<TakeDeliveryQualityCheck> detail(@PathVariable String id) {
        TakeDeliveryQualityCheck entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "质检记录不存在: " + id);
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<TakeDeliveryQualityCheck> create(@RequestBody TakeDeliveryQualityCheck entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<TakeDeliveryQualityCheck> update(@PathVariable String id,
                                                    @RequestBody TakeDeliveryQualityCheck entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "质检记录不存在: " + id);
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "质检记录不存在: " + id);
        service.removeById(id);
        return Result.ok();
    }
}
