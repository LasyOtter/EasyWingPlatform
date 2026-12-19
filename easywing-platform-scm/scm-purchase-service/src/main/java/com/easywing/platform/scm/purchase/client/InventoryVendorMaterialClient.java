package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 库存服务 供应商物料客户端（MTR_VdMateriel）
 * <p>
 * 供供应商协同门户（Task 82）查询库存服务 /api/v1/vendor-materials。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "inventoryVendorMaterialClient",
        name = "scm-inventory-service",
        url = "${scm.services.inventory-url}",
        fallbackFactory = InventoryVendorMaterialClientFallbackFactory.class)
public interface InventoryVendorMaterialClient {

    @GetMapping("/api/v1/vendor-materials")
    Result<Object> list(@RequestParam(required = false) String vdId);
}
