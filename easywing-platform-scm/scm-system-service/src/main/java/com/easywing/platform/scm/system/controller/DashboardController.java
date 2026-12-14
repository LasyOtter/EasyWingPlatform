package com.easywing.platform.scm.system.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.client.FinanceSettlementClient;
import com.easywing.platform.scm.system.client.InventoryAnalyticsClient;
import com.easywing.platform.scm.system.client.PurchaseAnalyticsClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据驾驶舱 控制器（Task 91）
 * <p>
 * kpi 聚合采购/库存/财务三域指标；trend 透传采购订单趋势；rank 透传供应商排行。
 * 各域指标端点故障时降级为 0/空，不阻断驾驶舱整体返回。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/analytics/dashboard")
@Tag(name = "数据驾驶舱")
public class DashboardController {

    private final PurchaseAnalyticsClient purchaseClient;
    private final InventoryAnalyticsClient inventoryClient;
    private final FinanceSettlementClient financeClient;

    public DashboardController(PurchaseAnalyticsClient purchaseClient,
                               InventoryAnalyticsClient inventoryClient,
                               FinanceSettlementClient financeClient) {
        this.purchaseClient = purchaseClient;
        this.inventoryClient = inventoryClient;
        this.financeClient = financeClient;
    }

    @GetMapping("/kpi")
    @Operation(summary = "驾驶舱核心指标（采购/库存/财务聚合）")
    public Result<Map<String, Object>> kpi() {
        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("purchase", safeData(purchaseClient.ordersOverview()));
        kpi.put("inventory", safeData(inventoryClient.inventoryOverview()));
        // 财务：退货结算单量
        Object finance = safeData(financeClient.settlementReturns());
        int settlementCount = finance instanceof List<?> list ? list.size() : 0;
        kpi.put("finance", Map.of("settlementReturnCount", settlementCount));
        return Result.ok(kpi);
    }

    @GetMapping("/trend")
    @Operation(summary = "采购订单趋势（Feign 透传采购服务）")
    public Result<Object> trend() {
        return passThrough(purchaseClient.ordersTrend());
    }

    @GetMapping("/rank")
    @Operation(summary = "供应商排行（Feign 透传采购服务）")
    public Result<Object> rank() {
        return passThrough(purchaseClient.supplierRank());
    }

    /** 取远端 data，失败降级空 Map */
    private Object safeData(Result<Object> remote) {
        return remote.isSuccess() ? remote.getData() : Map.of();
    }

    /** 透传远端结果，失败降级空 Map（驾驶舱不因单域故障整体失败） */
    private Result<Object> passThrough(Result<Object> remote) {
        return remote.isSuccess() ? remote : Result.ok(Map.of());
    }
}
