package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielHeader;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielLine;
import com.easywing.platform.scm.purchase.mapper.ApplyMaterielLineMapper;
import com.easywing.platform.scm.purchase.service.ApplyMaterielHeaderService;
import com.easywing.platform.scm.purchase.service.ApplyMaterielLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 采购申请 控制器（Task 44/45 申请与审批）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/requisitions")
@Tag(name = "采购申请")
public class ApplyMaterielHeaderController {

    private final ApplyMaterielHeaderService service;
    private final ApplyMaterielLineService lineService;
    private final ApplyMaterielLineMapper applyMaterielLineMapper;

    public ApplyMaterielHeaderController(
            ApplyMaterielHeaderService service,
            ApplyMaterielLineService lineService,
            ApplyMaterielLineMapper applyMaterielLineMapper) {
        this.service = service;
        this.lineService = lineService;
        this.applyMaterielLineMapper = applyMaterielLineMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ApplyMaterielHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ApplyMaterielHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ApplyMaterielHeader::getCreateDate);
        Page<ApplyMaterielHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ApplyMaterielHeader> detail(@PathVariable String id) {
        ApplyMaterielHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购申请不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "申请明细")
    public Result<List<ApplyMaterielLine>> lines(@PathVariable String id) {
        return Result.ok(
                lineService.lambdaQuery().eq(ApplyMaterielLine::getHeadId, id).list());
    }

    /**
     * 物料申购单打印数据（原 {@code Print_ApplyMateriel}）。
     * <p>抬头：申购单号/年份季节/设计师；明细带物料信息、供应商物料、可售库存与预计金额。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "物料申购单打印数据（抬头+明细）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        ApplyMaterielHeader head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购申请不存在: " + id);
        }
        java.util.List<java.util.Map<String, Object>> lines = applyMaterielLineMapper.selectPrintData(id);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("lines", lines);
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ApplyMaterielHeader> create(@RequestBody ApplyMaterielHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ApplyMaterielHeader> update(@PathVariable String id, @RequestBody ApplyMaterielHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购申请不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购申请不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交（草稿/已驳回 -> 待审批）")
    public Result<Void> submit(@PathVariable String id) {
        service.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审批通过（SYS_FlowConfig 多级审批，末级通过才终态）")
    public Result<Void> approve(@PathVariable String id) {
        service.approve(id);
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审批驳回（意见必填）")
    public Result<Void> reject(@PathVariable String id, @RequestBody OpinionRequest request) {
        service.reject(id, request.opinion());
        return Result.ok();
    }

    @PostMapping("/{id}/withdraw")
    @Operation(summary = "撤回（待审批 -> 草稿）")
    public Result<Void> withdraw(@PathVariable String id) {
        service.withdraw(id);
        return Result.ok();
    }

    /** 驳回意见请求体 */
    record OpinionRequest(String opinion) {}
}
