package com.easywing.platform.scm.finance.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 生产服务 退货入库客户端（PDC_StorageReturnHeader）
 * <p>
 * 供退货结算（Task 86）校验退款金额不得大于退货金额（/api/v1/returns）。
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

    @GetMapping("/api/v1/returns/{id}")
    Result<Object> detail(@PathVariable("id") String id);
}
