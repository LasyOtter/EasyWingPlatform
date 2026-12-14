package com.easywing.platform.scm.finance.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 生产服务退货客户端降级工厂（服务不可用时返回 503，退货结算校验抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class ProductionReturnClientFallbackFactory implements FallbackFactory<ProductionReturnClient> {

    @Override
    public ProductionReturnClient create(Throwable cause) {
        String msg = "生产服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new ProductionReturnClient() {
            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
