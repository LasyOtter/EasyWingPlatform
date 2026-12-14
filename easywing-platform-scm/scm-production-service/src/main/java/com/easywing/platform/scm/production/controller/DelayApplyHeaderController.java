package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;
import com.easywing.platform.scm.production.entity.DelayApplyLine;
import com.easywing.platform.scm.production.service.DelayApplyHeaderService;
import com.easywing.platform.scm.production.service.DelayApplyLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 延期申请单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/delay-applies")
@Tag(name = "延期申请单")
@RequiredArgsConstructor
public class DelayApplyHeaderController {

    private final DelayApplyHeaderService service;
    private final DelayApplyLineService lineService;

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<DelayApplyHeader>> list(PageQuery query) {
        LambdaQueryWrapper<DelayApplyHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DelayApplyHeader::getCreateDate);
        Page<DelayApplyHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<DelayApplyHeader> detail(@PathVariable String id) {
        DelayApplyHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "延期申请单不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "延期明细列表")
    public Result<List<DelayApplyLine>> lines(@PathVariable String id) {
        return Result.ok(lineService.lambdaQuery()
                .eq(DelayApplyLine::getHeadId, id).list());
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<DelayApplyHeader> create(@RequestBody DelayApplyHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<DelayApplyHeader> update(@PathVariable String id,
                                            @RequestBody DelayApplyHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "延期申请单不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "延期申请单不存在: " + id);
        lineService.lambdaUpdate().eq(DelayApplyLine::getHeadId, id).remove();
        service.removeById(id);
        return Result.ok();
    }

    /**
     * 货期提前申请的前置校验（原 {@code PDC/EarlyDelivery/Check_Add}）。
     */
    @GetMapping("/can-apply-early")
    @Operation(summary = "是否可申请货期提前（需该采购行已有延期申请）")
    public Result<java.util.Map<String, Object>> canApplyEarly(@RequestParam String poProductLineId) {
        boolean ok = service.canApplyEarly(poProductLineId);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("poProductLineId", poProductLineId);
        out.put("canApplyEarly", ok);
        return Result.ok(out);
    }
}
