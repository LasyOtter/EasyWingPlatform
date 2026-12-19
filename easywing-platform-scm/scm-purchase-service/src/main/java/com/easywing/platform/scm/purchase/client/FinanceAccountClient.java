package com.easywing.platform.scm.purchase.client;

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
 * 财务服务 应付账款客户端（FNC_AccountHeader）
 * <p>
 * 供采购合同（Task 49）透传财务服务 /api/v1/accounts，
 * 合同签订/终止（sign/terminate）状态机已在财务侧实现。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "financeAccountClient",
        name = "scm-finance-service",
        url = "${scm.services.finance-url}",
        fallbackFactory = FinanceAccountClientFallbackFactory.class)
public interface FinanceAccountClient {

    @GetMapping("/api/v1/accounts")
    Result<Object> list(@RequestParam(required = false) String vdCode);

    @GetMapping("/api/v1/accounts/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PostMapping("/api/v1/accounts")
    Result<Object> create(@RequestBody Map<String, Object> entity);

    @PutMapping("/api/v1/accounts/{id}/sign")
    Result<Object> sign(@PathVariable("id") String id, @RequestParam(required = false) String user);

    @PutMapping("/api/v1/accounts/{id}/terminate")
    Result<Object> terminate(@PathVariable("id") String id, @RequestParam(required = false) String user);
}
