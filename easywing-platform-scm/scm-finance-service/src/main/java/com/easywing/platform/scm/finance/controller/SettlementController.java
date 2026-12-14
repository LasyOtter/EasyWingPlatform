package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.PrePayHeader;
import com.easywing.platform.scm.finance.entity.PrePayLine;
import com.easywing.platform.scm.finance.service.PrePayHeaderService;
import com.easywing.platform.scm.finance.service.PrePayLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 退货结算 控制器（Task 86）
 * <p>
 * 退货预付款结算（FNC_PrePayHeader）：提交/审批复用预付款状态机（状态存 Att4）；
 * 提交时经 Feign 校验退款金额不得超过退货金额（退货单 PDC_StorageReturnHeader 属生产服务）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/settlement/returns")
@Tag(name = "退货结算")
@RequiredArgsConstructor
public class SettlementController {

    private final PrePayHeaderService service;
    private final PrePayLineService lineService;

    @GetMapping
    @Operation(summary = "退货结算单列表")
    public Result<PageResult<PrePayHeader>> list(PageQuery query) {
        LambdaQueryWrapper<PrePayHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PrePayHeader::getCreateDate);
        Page<PrePayHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "退货结算单详情")
    public Result<PrePayHeader> detail(@PathVariable String id) {
        PrePayHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货结算单不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "预结明细行")
    public Result<List<PrePayLine>> lines(@PathVariable String id) {
        return Result.ok(lineService.lambdaQuery().eq(PrePayLine::getHeadId, id).list());
    }

    @PutMapping("/{id}/submit")
    @Operation(summary = "提交（校验退款账号/退款金额≤退货金额）")
    public Result<Void> submit(@PathVariable String id) {
        service.submit(id);
        return Result.ok();
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "审批通过（进入待退款/冲抵状态）")
    public Result<Void> approve(@PathVariable String id) {
        service.approve(id);
        return Result.ok();
    }
}
