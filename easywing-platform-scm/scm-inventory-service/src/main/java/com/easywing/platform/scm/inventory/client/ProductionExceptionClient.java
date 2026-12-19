package com.easywing.platform.scm.inventory.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 生产履约服务 异常单客户端（PDC_Exception）
 * <p>
 * 供库存异常（Task 68）透传生产服务 /api/v1/exceptions
 * （PENDING→PROCESSING→COMPLETED 状态机）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "productionExceptionClient",
        name = "scm-production-service",
        url = "${scm.services.production-url}",
        fallbackFactory = ProductionExceptionClientFallbackFactory.class)
public interface ProductionExceptionClient {

    @GetMapping("/api/v1/exceptions")
    Result<Object> list(@RequestParam(required = false) String status);

    @GetMapping("/api/v1/exceptions/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PostMapping("/api/v1/exceptions")
    Result<Object> create(@RequestBody Map<String, Object> entity);

    @PutMapping("/api/v1/exceptions/{id}/handle")
    Result<Object> handle(@PathVariable("id") String id, @RequestBody Map<String, Object> request);

    @PutMapping("/api/v1/exceptions/{id}/complete")
    Result<Object> complete(@PathVariable("id") String id, @RequestParam(required = false) String user);
}
