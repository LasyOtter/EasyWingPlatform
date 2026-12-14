package com.easywing.platform.scm.production.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 库存服务客户端降级工厂（服务不可用时返回 503，退货出库校验降级放行或抛错视调用方）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class InventoryClientFallbackFactory implements FallbackFactory<InventoryClient> {

    @Override
    public InventoryClient create(Throwable cause) {
        String msg = "库存服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new InventoryClient() {
            @Override
            public Result<Object> stocks(String mtrCodeId) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> stock(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
