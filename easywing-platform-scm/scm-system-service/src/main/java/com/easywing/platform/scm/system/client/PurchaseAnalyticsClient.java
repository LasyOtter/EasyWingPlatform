package com.easywing.platform.scm.system.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 采购服务 分析客户端
 * <p>
 * 供数据驾驶舱（Task 91）聚合采购/订单分析指标与供应商排行。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "purchaseAnalyticsClient",
        name = "scm-purchase-service",
        url = "${scm.services.purchase-url}",
        fallbackFactory = PurchaseAnalyticsClientFallbackFactory.class)
public interface PurchaseAnalyticsClient {

    @GetMapping("/api/v1/analytics/orders/overview")
    Result<Object> ordersOverview();

    @GetMapping("/api/v1/analytics/orders/trend")
    Result<Object> ordersTrend();

    @GetMapping("/api/v1/analytics/purchase/supplier")
    Result<Object> supplierRank();
}
