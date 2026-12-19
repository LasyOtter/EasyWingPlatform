package com.easywing.platform.scm.system.client;

import com.easywing.platform.scm.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 财务服务 结算客户端
 * <p>
 * 供数据驾驶舱（Task 91）聚合退货结算单量。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "financeSettlementClient",
        name = "scm-finance-service",
        url = "${scm.services.finance-url}",
        fallbackFactory = FinanceSettlementClientFallbackFactory.class)
public interface FinanceSettlementClient {

    @GetMapping("/api/v1/settlement/returns")
    Result<Object> settlementReturns();
}
