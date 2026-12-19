package com.easywing.platform.scm.system.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 采购服务分析客户端降级工厂（服务不可用时返回 503，Dashboard/Portal safeData 降级空 Map，驾驶舱不整体失败）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class PurchaseAnalyticsClientFallbackFactory implements FallbackFactory<PurchaseAnalyticsClient> {

    @Override
    public PurchaseAnalyticsClient create(Throwable cause) {
        String msg = "采购服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new PurchaseAnalyticsClient() {
            @Override
            public Result<Object> ordersOverview() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> ordersTrend() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> supplierRank() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
