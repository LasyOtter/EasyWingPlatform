package com.easywing.platform.scm.system.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 库存服务 分析客户端
 * <p>
 * 供数据驾驶舱（Task 91）聚合库存总量/可用/冻结指标。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "inventoryAnalyticsClient",
        name = "scm-inventory-service",
        url = "${scm.services.inventory-url}",
        fallbackFactory = InventoryAnalyticsClientFallbackFactory.class)
public interface InventoryAnalyticsClient {

    @GetMapping("/api/v1/analytics/inventory/overview")
    Result<Object> inventoryOverview();
}
