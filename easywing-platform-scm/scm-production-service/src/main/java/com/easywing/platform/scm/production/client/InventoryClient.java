package com.easywing.platform.scm.production.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 库存服务 客户端（MTR_Inventory）
 * <p>
 * 供退货出库校验库存量：查询库存服务 /api/v1/inventory/stocks。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "inventoryClient",
        name = "scm-inventory-service",
        url = "${scm.services.inventory-url}",
        fallbackFactory = InventoryClientFallbackFactory.class)
public interface InventoryClient {

    @GetMapping("/api/v1/inventory/stocks")
    Result<Object> stocks(@RequestParam(required = false) String mtrCodeId);

    @GetMapping("/api/v1/inventory/stocks/{id}")
    Result<Object> stock(@PathVariable("id") String id);
}
