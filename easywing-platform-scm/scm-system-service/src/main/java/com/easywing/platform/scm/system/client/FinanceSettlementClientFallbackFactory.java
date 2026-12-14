package com.easywing.platform.scm.system.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 财务服务结算客户端降级工厂（服务不可用时返回 503，Dashboard KPI finance 域 safeData 降级空——驾驶舱不整体失败）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class FinanceSettlementClientFallbackFactory implements FallbackFactory<FinanceSettlementClient> {

    @Override
    public FinanceSettlementClient create(Throwable cause) {
        String msg = "财务服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new FinanceSettlementClient() {
            @Override
            public Result<Object> settlementReturns() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
