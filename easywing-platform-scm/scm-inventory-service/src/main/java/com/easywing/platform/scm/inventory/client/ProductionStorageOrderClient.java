package com.easywing.platform.scm.inventory.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 生产履约服务 入库单客户端（PDC_StorageOrderHeader）
 * <p>
 * 供库存入库（Task 55）透传生产服务 /api/v1/storage-orders，
 * 入库确认通过更新单据状态（Att4=CONFIRMED）。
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

    @GetMapping("/api/v1/storage-orders")
    Result<Object> list();

    @GetMapping("/api/v1/storage-orders/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PutMapping("/api/v1/storage-orders/{id}")
    Result<Object> update(@PathVariable("id") String id, @RequestBody Map<String, Object> entity);
}
