package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 生产履约服务 退货单客户端（PDC_StorageReturnHeader）
 * <p>
 * 供采购退货（Task 53）透传生产服务 /api/v1/returns（DRAFT→PENDING→OUTBOUNDED→COMPLETED 状态机）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "productionReturnClient",
        name = "scm-production-service",
        url = "${scm.services.production-url}",
        fallbackFactory = ProductionReturnClientFallbackFactory.class)
public interface ProductionReturnClient {

    @GetMapping("/api/v1/returns")
    Result<Object> list();

    @GetMapping("/api/v1/returns/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PostMapping("/api/v1/returns")
    Result<Object> create(@RequestBody Map<String, Object> entity);

    @PostMapping("/api/v1/returns/{id}/submit")
    Result<Object> submit(@PathVariable("id") String id);

    @PostMapping("/api/v1/returns/{id}/audit")
    Result<Object> audit(@PathVariable("id") String id);

    @PostMapping("/api/v1/returns/{id}/outbound")
    Result<Object> outbound(@PathVariable("id") String id);
}
