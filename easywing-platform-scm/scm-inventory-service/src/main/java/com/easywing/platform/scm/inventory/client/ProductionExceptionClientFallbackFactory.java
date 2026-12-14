package com.easywing.platform.scm.inventory.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 生产履约服务异常单客户端降级工厂（服务不可用时返回 503，调用方 ExceptionsController 透传抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class ProductionExceptionClientFallbackFactory implements FallbackFactory<ProductionExceptionClient> {

    @Override
    public ProductionExceptionClient create(Throwable cause) {
        String msg = "生产履约服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new ProductionExceptionClient() {
            @Override
            public Result<Object> list(String status) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> create(Map<String, Object> entity) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> handle(String id, Map<String, Object> request) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> complete(String id, String user) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
