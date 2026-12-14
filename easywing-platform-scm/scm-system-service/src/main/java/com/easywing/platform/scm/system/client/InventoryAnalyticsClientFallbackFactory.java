package com.easywing.platform.scm.system.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 库存服务分析客户端降级工厂（服务不可用时返回 503，Dashboard KPI inventory 域 safeData 降级空 Map——修复 inventory 宕机整体 500 的缺陷）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class InventoryAnalyticsClientFallbackFactory implements FallbackFactory<InventoryAnalyticsClient> {

    @Override
    public InventoryAnalyticsClient create(Throwable cause) {
        String msg = "库存服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new InventoryAnalyticsClient() {
            @Override
            public Result<Object> inventoryOverview() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
