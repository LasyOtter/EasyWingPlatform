package com.easywing.platform.scm.item.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 销售服务 客户端（下架校验用）
 * <p>
 * 查询指定商品是否仍存在未完成销售订单（排除 CANCELLED/COMPLETED）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "salesOrderClient",
        name = "scm-sales-service",
        url = "${scm.services.sales-url}",
        fallbackFactory = SalesOrderClientFallbackFactory.class)
public interface SalesOrderClient {

    /** 返回 {itemSkcId, unfinishedCount} */
    @GetMapping("/api/v1/orders/unfinished-by-skc")
    Result<Map<String, Object>> unfinishedBySkc(@RequestParam("itemSkcId") String itemSkcId);
}
