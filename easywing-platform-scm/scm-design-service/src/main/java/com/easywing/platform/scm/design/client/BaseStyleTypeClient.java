package com.easywing.platform.scm.design.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 基础资料服务 款式类型客户端（BASE_StyleType）
 * <p>
 * 供设计管理（Task 22）新建设计档案时校验款式类型存在且启用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "baseStyleTypeClient",
        name = "scm-base-service",
        url = "${scm.services.base-url}",
        fallbackFactory = BaseStyleTypeClientFallbackFactory.class)
public interface BaseStyleTypeClient {

    @GetMapping("/api/v1/style-types/{id}")
    Result<Object> detail(@PathVariable("id") String id);
}
