package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 生产履约服务入库单客户端降级工厂（服务不可用时返回 503，质检自动入库路径抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class ProductionStorageOrderClientFallbackFactory implements FallbackFactory<ProductionStorageOrderClient> {

    @Override
    public ProductionStorageOrderClient create(Throwable cause) {
        String msg = "生产履约服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new ProductionStorageOrderClient() {
            @Override
            public Result<Object> create(Map<String, Object> entity) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
