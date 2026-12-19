package com.easywing.platform.scm.item.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 生产域商品引用校验 客户端（item 服务删除前反查）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "productionItemSkcRefClient",
        name = "scm-production-service",
        url = "${scm.services.production-url}",
        fallbackFactory = ProductionItemSkcRefClientFallbackFactory.class)
public interface ProductionItemSkcRefClient {

    /** 返回 {itemSkcId, count, ...明细} */
    @GetMapping("/api/v1/item-skc-refs/count")
    Result<Map<String, Object>> count(@RequestParam("itemSkcId") String itemSkcId);
}
