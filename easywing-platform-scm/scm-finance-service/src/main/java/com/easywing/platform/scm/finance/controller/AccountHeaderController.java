package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.AccountHeader;
import com.easywing.platform.scm.finance.entity.AccountLine;
import com.easywing.platform.scm.finance.service.AccountHeaderService;
import com.easywing.platform.scm.finance.service.AccountLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 应付账款 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "应付账款")
@RequiredArgsConstructor
public class AccountHeaderController {

    private final AccountHeaderService service;
    private final AccountLineService lineService;

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<AccountHeader>> list(PageQuery query) {
        LambdaQueryWrapper<AccountHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AccountHeader::getCreateDate);
        Page<AccountHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<AccountHeader> detail(@PathVariable String id) {
        AccountHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "应付账款不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "应付明细列表")
    public Result<List<AccountLine>> lines(@PathVariable String id) {
        return Result.ok(lineService.lambdaQuery()
                .eq(AccountLine::getHeadId, id).list());
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<AccountHeader> create(@RequestBody AccountHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<AccountHeader> update(@PathVariable String id, @RequestBody AccountHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "应付账款不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "应付账款不存在: " + id);
        lineService.lambdaUpdate().eq(AccountLine::getHeadId, id).remove();
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/verify")
    @Operation(summary = "核销")
    public Result<Void> verify(@PathVariable String id, @RequestBody VerifyRequest req) {
        service.verify(id, req.checkNo());
        return Result.ok();
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "关闭应付")
    public Result<Void> close(@PathVariable String id) {
        service.close(id);
        return Result.ok();
    }

    record VerifyRequest(String checkNo) {}
}
