package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 设计服务 供应商物料报价客户端（CST_VdMtrPrice）
 * <p>
 * 供采购比价（Task 48）查询/写入设计服务 /api/v1/vendor-prices 报价矩阵。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "designVendorPriceClient",
        name = "scm-design-service",
        url = "${scm.services.design-url}",
        fallbackFactory = DesignVendorPriceClientFallbackFactory.class)
public interface DesignVendorPriceClient {

    @GetMapping("/api/v1/vendor-prices")
    Result<Object> list(@RequestParam(required = false) String vdId, @RequestParam(required = false) String mtrCodeId);

    @PostMapping("/api/v1/vendor-prices")
    Result<Object> create(@RequestBody Map<String, Object> entity);
}
