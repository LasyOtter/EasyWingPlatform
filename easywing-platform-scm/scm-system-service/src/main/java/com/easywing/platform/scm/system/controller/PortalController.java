package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.client.FinanceSettlementClient;
import com.easywing.platform.scm.system.client.InventoryAnalyticsClient;
import com.easywing.platform.scm.system.client.PurchaseAnalyticsClient;
import com.easywing.platform.scm.system.entity.Notice;
import com.easywing.platform.scm.system.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 供应链协同门户 控制器（Task 81 协同门户 + Task 83 采购消息）
 * <p>
 * 消息部分基于 SYS_Notice 本地实现；overview/todos/feeds 经 Feign 聚合
 * 采购/库存/财务三域指标，单域故障降级空数据不阻断门户整体返回。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/portal")
@Tag(name = "协同门户")
public class PortalController {

    private final NoticeService noticeService;
    private final PurchaseAnalyticsClient purchaseClient;
    private final InventoryAnalyticsClient inventoryClient;
    private final FinanceSettlementClient financeClient;

    public PortalController(NoticeService noticeService,
                            PurchaseAnalyticsClient purchaseClient,
                            InventoryAnalyticsClient inventoryClient,
                            FinanceSettlementClient financeClient) {
        this.noticeService = noticeService;
        this.purchaseClient = purchaseClient;
        this.inventoryClient = inventoryClient;
        this.financeClient = financeClient;
    }

    @GetMapping("/messages")
    @Operation(summary = "采购消息列表（已发布通知，未读置顶）")
    public Result<PageResult<Notice>> messages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageObj = noticeService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new LambdaQueryWrapper<Notice>()
                        .eq(Notice::getIsPublish, true)
                        .orderByDesc(Notice::getPublishDate));
        return Result.ok(PageResult.of(pageObj));
    }

    @GetMapping("/messages/{id}")
    @Operation(summary = "消息详情（自动标记已读）")
    public Result<Notice> messageDetail(@PathVariable Integer id,
                                        @RequestParam(required = false) String user) {
        Notice entity = noticeService.getById(id);
        if (entity == null || !Boolean.TRUE.equals(entity.getIsPublish())) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "消息不存在: " + id);
        }
        noticeService.read(id, user);
        return Result.ok(entity);
    }

    @PostMapping("/messages")
    @Operation(summary = "发布采购消息（标题/内容必填，保存并发布）")
    public Result<Notice> publishMessage(@RequestBody Notice entity) {
        entity.setId(null);
        noticeService.save(entity);
        noticeService.publish(entity.getId(), entity.getPublishBy());
        return Result.ok(entity);
    }

    @GetMapping("/overview")
    @Operation(summary = "门户总览（Feign 聚合采购/库存/财务待办卡片）")
    public Result<Map<String, Object>> overview() {
        long noticeCount = noticeService.count(new LambdaQueryWrapper<Notice>().eq(Notice::getIsPublish, true));
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("noticeCount", noticeCount);
        overview.put("purchase", safeData(purchaseClient.ordersOverview()));
        overview.put("inventory", safeData(inventoryClient.inventoryOverview()));
        overview.put("financeSettlementCount",
                safeData(financeClient.settlementReturns()) instanceof List<?> list ? list.size() : 0);
        return Result.ok(overview);
    }

    @GetMapping("/todos")
    @Operation(summary = "待办列表（Feign 聚合各域待办卡片）")
    public Result<List<Map<String, Object>>> todos() {
        List<Map<String, Object>> todos = new ArrayList<>();
        todos.add(Map.of("domain", "purchase", "title", "采购订单跟进",
                "summary", safeData(purchaseClient.ordersOverview())));
        todos.add(Map.of("domain", "inventory", "title", "库存监控",
                "summary", safeData(inventoryClient.inventoryOverview())));
        todos.add(Map.of("domain", "finance", "title", "退货结算",
                "count", safeData(financeClient.settlementReturns()) instanceof List<?> list ? list.size() : 0));
        return Result.ok(todos);
    }

    @GetMapping("/feeds")
    @Operation(summary = "业务动态（Feign 聚合各域趋势与排行）")
    public Result<List<Map<String, Object>>> feeds() {
        List<Map<String, Object>> feeds = new ArrayList<>();
        feeds.add(Map.of("type", "purchaseTrend", "title", "采购订单趋势",
                "data", safeData(purchaseClient.ordersTrend())));
        feeds.add(Map.of("type", "supplierRank", "title", "供应商排行",
                "data", safeData(purchaseClient.supplierRank())));
        feeds.add(Map.of("type", "inventory", "title", "库存总览",
                "data", safeData(inventoryClient.inventoryOverview())));
        return Result.ok(feeds);
    }

    /** 取远端 data，失败降级空 Map（门户不因单域故障整体失败） */
    private Object safeData(Result<Object> remote) {
        return remote.isSuccess() ? remote.getData() : Map.of();
    }
}
