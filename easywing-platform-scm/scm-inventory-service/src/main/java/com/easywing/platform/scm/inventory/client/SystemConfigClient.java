package com.easywing.platform.scm.inventory.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 系统服务 配置客户端（Sys_Config）
 * <p>
 * 供库存策略（Task 69）透传系统服务 /api/v1/system/config 配置读写。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "systemConfigClient",
        name = "scm-system-service",
        url = "${scm.services.system-url}",
        fallbackFactory = SystemConfigClientFallbackFactory.class)
public interface SystemConfigClient {

    @GetMapping("/api/v1/system/config")
    Result<Object> list();

    @GetMapping("/api/v1/system/config/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PutMapping("/api/v1/system/config/{id}")
    Result<Object> update(@PathVariable("id") String id, @RequestBody Map<String, Object> entity);
}
