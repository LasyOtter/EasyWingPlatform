package com.easywing.platform.scm.sales.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 生产履约服务送货单客户端降级工厂（服务不可用时返回 503，物流单创建校验抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class ProductionDeliveryClientFallbackFactory implements FallbackFactory<ProductionDeliveryClient> {

    @Override
    public ProductionDeliveryClient create(Throwable cause) {
        String msg = "生产履约服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new ProductionDeliveryClient() {
            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
