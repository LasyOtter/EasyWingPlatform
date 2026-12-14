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
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预付款 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/pre-payments")
@Tag(name = "预付款")
@RequiredArgsConstructor
public class PrePayHeaderController {

    private final PrePayHeaderService service;
    private final PrePayLineService lineService;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<PrePayHeader>> list(PageQuery query) {
        LambdaQueryWrapper<PrePayHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PrePayHeader::getCreateDate);
        Page<PrePayHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<PrePayHeader> detail(@PathVariable String id) {
        PrePayHeader entity = service.getById(id);
        if (entity == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预付款单不存在: " + id);
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "预付款明细列表")
    public Result<List<PrePayLine>> lines(@PathVariable String id) {
        return Result.ok(lineService.lambdaQuery()
                .eq(PrePayLine::getHeadId, id).list());
    }

    /**
     * 预付款单打印数据（原 {@code Print_PrePay}）。
     * <p>抬头：单号/供应商/创建日期/预付款合计/备注；明细：单号/SPU/订单类别/采购量/订单金额/预付金额。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "预付款单打印数据（抬头+明细+合计）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        PrePayHeader head = service.getById(id);
        if (head == null) throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预付款单不存在: " + id);
        List<java.util.Map<String, Object>> lines = jdbcTemplate.queryForList("""
                SELECT l.OrderNum AS orderNum, l.PreStyle AS preStyle, l.SkcCode AS skcCode,
                       l.PrePayPer AS prePayPer, l.PrePayAmt AS prePayAmt,
                       l.IsHandSettle AS isHandSettle, l.Remark AS remark
                  FROM FNC_PrePayLine l
                 WHERE l.HeadId = ?
                 ORDER BY l.OrderNum
                """, id);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("lines", lines);
        double total = 0d;
        for (java.util.Map<String, Object> l : lines) {
            Object v = l.get("prePayAmt");
            if (v instanceof Number n) total += n.doubleValue();
        }
        out.put("prePayAmtTotal", total);
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<PrePayHeader> create(@RequestBody PrePayHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<PrePayHeader> update(@PathVariable String id, @RequestBody PrePayHeader entity) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预付款单不存在: " + id);
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "预付款单不存在: " + id);
        lineService.lambdaUpdate().eq(PrePayLine::getHeadId, id).remove();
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
    public Result<Void> approve(@PathVariable String id) {
        service.approve(id);
        return Result.ok();
    }
}
