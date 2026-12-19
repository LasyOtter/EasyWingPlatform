package com.easywing.platform.scm.sales.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 生产履约服务 送货单客户端（PDC_TakeDelivery）
 * <p>
 * 供物流单创建校验送货单有效性（/api/v1/deliveries）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "productionDeliveryClient",
        name = "scm-production-service",
        url = "${scm.services.production-url}",
        fallbackFactory = ProductionDeliveryClientFallbackFactory.class)
public interface ProductionDeliveryClient {

    @GetMapping("/api/v1/deliveries/{id}")
    Result<Object> detail(@PathVariable("id") String id);
}
