package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.CostAccountHeader;
import com.easywing.platform.scm.finance.entity.CostAccountLine;
import com.easywing.platform.scm.finance.service.CostAccountHeaderService;
import com.easywing.platform.scm.finance.service.CostAccountLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购结算单 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/cost-accounts")
@Tag(name = "采购结算单")
@RequiredArgsConstructor
public class CostAccountHeaderController {

    private final CostAccountHeaderService service;
    private final CostAccountLineService lineService;

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<CostAccountHeader>> list(PageQuery query) {
        LambdaQueryWrapper<CostAccountHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(CostAccountHeader::getCreateDate);
        Page<CostAccountHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<CostAccountHeader> detail(@PathVariable String id) {
        CostAccountHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "结算单不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "结算明细列表")
    public Result<List<CostAccountLine>> lines(@PathVariable String id) {
        return Result.ok(lineService.lambdaQuery()
                .eq(CostAccountLine::getHeadId, id).list());
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<CostAccountHeader> create(@RequestBody CostAccountHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<CostAccountHeader> update(@PathVariable String id,
                                             @RequestBody CostAccountHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "结算单不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "结算单不存在: " + id);
        lineService.lambdaUpdate().eq(CostAccountLine::getHeadId, id).remove();
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交审核")
    public Result<Void> submit(@PathVariable String id) {
        service.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过")
    public Result<Void> approve(@PathVariable String id, @RequestBody ApproveRequest req) {
        service.approve(id, req.approveUser());
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核驳回")
    public Result<Void> reject(@PathVariable String id, @RequestBody RejectRequest req) {
        service.reject(id, req.reason());
        return Result.ok();
    }

    record ApproveRequest(String approveUser) {}
    record RejectRequest(String reason) {}
}
