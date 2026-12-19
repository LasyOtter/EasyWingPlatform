package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 生产履约服务 入库单客户端（PDC_StorageOrderHeader）
 * <p>
 * 供质检合格自动入库（Task 52）向生产服务 /api/v1/storage-orders 创建入库单
 * （OrderNum + StorageCategory 必填）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "productionStorageOrderClient",
        name = "scm-production-service",
        url = "${scm.services.production-url}",
        fallbackFactory = ProductionStorageOrderClientFallbackFactory.class)
public interface ProductionStorageOrderClient {

    @PostMapping("/api/v1/storage-orders")
    Result<Object> create(@RequestBody Map<String, Object> entity);
}
