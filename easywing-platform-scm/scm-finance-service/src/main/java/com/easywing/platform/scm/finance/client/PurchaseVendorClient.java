package com.easywing.platform.scm.finance.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 采购服务 供应商客户端（VD_Vendor）
 * <p>
 * 供合同签订校验供应商启用状态（/api/v1/vendors）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "purchaseVendorClient",
        name = "scm-purchase-service",
        url = "${scm.services.purchase-url}",
        fallbackFactory = PurchaseVendorClientFallbackFactory.class)
public interface PurchaseVendorClient {

    @GetMapping("/api/v1/vendors")
    Result<Object> list();

    @GetMapping("/api/v1/vendors/{id}")
    Result<Object> detail(@PathVariable("id") String id);
}
