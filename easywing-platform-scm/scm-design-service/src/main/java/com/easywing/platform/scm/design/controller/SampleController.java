package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.Sample;
import com.easywing.platform.scm.design.service.SampleService;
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
 * 样品管理 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/samples")
@Tag(name = "样品管理")
public class SampleController {

    private final SampleService service;

    public SampleController(SampleService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<Sample>> list(PageQuery query) {
        LambdaQueryWrapper<Sample> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Sample::getCreateDate);
        Page<Sample> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/with-detail")
    @Operation(summary = "样衣外发/库存列表（工单+设计+颜色+仓库名回填，原 SamplePutOut/SampleInvIn）")
    public Result<PageResult<java.util.Map<String, Object>>> withDetail(
            PageQuery query,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String designCode,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String sampleNo) {
        return Result.ok(service.pageWithDetail(query, designCode, sampleNo));
    }

    @PostMapping("/inv-in")
    @Operation(summary = "样衣入库新增（样衣编号唯一，原 SampleInvIn._Add）")
    public Result<Sample> invIn(@RequestBody Sample entity) {
        return Result.ok(service.createSample(entity));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Sample> detail(@PathVariable String id) {
        Sample entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品管理不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<Sample> create(@RequestBody Sample entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<Sample> update(@PathVariable String id, @RequestBody Sample entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品管理不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品管理不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/start-produce")
    @Operation(summary = "开始制作（待制作 -> 制作中）")
    public Result<Void> startProduce(@PathVariable String id) {
        service.startProduce(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit-review")
    @Operation(summary = "提交评审（制作中 -> 待评审）")
    public Result<Void> submitReview(@PathVariable String id) {
        service.submitReview(id);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "完成（待评审 -> 已完成）")
    public Result<Void> complete(@PathVariable String id) {
        service.complete(id);
        return Result.ok();
    }
}
