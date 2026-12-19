package com.easywing.platform.scm.sales.controller;

import static com.easywing.platform.scm.common.constant.ScmStatus.CANCELLED;
import static com.easywing.platform.scm.common.constant.ScmStatus.COMPLETED;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.entity.SoLine;
import com.easywing.platform.scm.sales.service.SoHeaderService;
import com.easywing.platform.scm.sales.service.SoLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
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

/**
 * 销售订单 控制器（Task 71）
 * <p>
 * 状态机：DRAFT -> PENDING -> APPROVED -> ALLOCATED -> SHIPPED -> SIGNED -> COMPLETED，
 * DRAFT/PENDING/APPROVED 可取消。列表支持订单号/客户/日期/状态组合筛选。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "销售订单")
public class SoHeaderController {

    private final SoHeaderService service;
    private final SoLineService lineService;

    public SoHeaderController(SoHeaderService service, SoLineService lineService) {
        this.service = service;
        this.lineService = lineService;
    }

    @GetMapping
    @Operation(summary = "列表（分页，可按订单号/客户/日期/状态筛选）")
    public Result<PageResult<SoHeader>> list(
            PageQuery query,
            @RequestParam(required = false) String orderNum,
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo) {
        LambdaQueryWrapper<SoHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(orderNum), SoHeader::getOrderNum, orderNum)
                .eq(StringUtils.hasText(customerId), SoHeader::getCustomerId, customerId)
                .eq(StringUtils.hasText(orderStatus), SoHeader::getOrderStatus, orderStatus)
                .ge(dateFrom != null, SoHeader::getOrderDate, dateFrom)
                .le(dateTo != null, SoHeader::getOrderDate, dateTo)
                .orderByDesc(SoHeader::getCreateDate);
        Page<SoHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<SoHeader> detail(@PathVariable String id) {
        SoHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "订单明细")
    public Result<List<SoLine>> lines(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + id);
        }
        return Result.ok(lineService.lambdaQuery().eq(SoLine::getHeadId, id).list());
    }

    @GetMapping("/unfinished-by-skc")
    @Operation(summary = "统计某商品未完成订单数（下架校验用：排除 CANCELLED/COMPLETED）")
    public Result<Map<String, Object>> unfinishedBySkc(@RequestParam String itemSkcId) {
        List<String> lineHeadIds = lineService.lambdaQuery().eq(SoLine::getItemSkcId, itemSkcId).list().stream()
                .map(SoLine::getHeadId)
                .distinct()
                .toList();
        if (lineHeadIds.isEmpty()) {
            return Result.ok(Map.of("itemSkcId", itemSkcId, "unfinishedCount", 0));
        }
        long count = service.lambdaQuery()
                .in(SoHeader::getHeadId, lineHeadIds)
                .notIn(SoHeader::getOrderStatus, CANCELLED, COMPLETED)
                .count();
        return Result.ok(Map.of("itemSkcId", itemSkcId, "unfinishedCount", count));
    }

    @PostMapping
    @Operation(summary = "新增（订单号自动生成，客户须启用）")
    public Result<SoHeader> create(@RequestBody SoHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新（仅草稿可编辑，订单号不可修改）")
    public Result<SoHeader> update(@PathVariable String id, @RequestBody SoHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（仅草稿，级联删除明细）")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交：DRAFT -> PENDING（校验明细与信用额度）")
    public Result<Void> submit(@PathVariable String id) {
        service.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过：PENDING -> APPROVED")
    public Result<Void> approve(@PathVariable String id) {
        service.approve(id);
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核驳回：PENDING -> DRAFT（意见必填）")
    public Result<Void> reject(@PathVariable String id, @RequestBody OpinionRequest request) {
        service.reject(id, request.opinion());
        return Result.ok();
    }

    @PostMapping("/{id}/allocate")
    @Operation(summary = "开始配货：APPROVED -> ALLOCATED")
    public Result<Void> allocate(@PathVariable String id) {
        service.allocate(id);
        return Result.ok();
    }

    @PostMapping("/{id}/ship")
    @Operation(summary = "发货：ALLOCATED -> SHIPPED")
    public Result<Void> ship(@PathVariable String id) {
        service.ship(id);
        return Result.ok();
    }

    @PostMapping("/{id}/sign")
    @Operation(summary = "签收：SHIPPED -> SIGNED")
    public Result<Void> sign(@PathVariable String id) {
        service.sign(id);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "结算完成：SIGNED -> COMPLETED")
    public Result<Void> complete(@PathVariable String id) {
        service.complete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消：DRAFT/PENDING/APPROVED -> CANCELLED")
    public Result<Void> cancel(@PathVariable String id) {
        service.cancel(id);
        return Result.ok();
    }

    /** 驳回意见请求体 */
    record OpinionRequest(String opinion) {}
}
