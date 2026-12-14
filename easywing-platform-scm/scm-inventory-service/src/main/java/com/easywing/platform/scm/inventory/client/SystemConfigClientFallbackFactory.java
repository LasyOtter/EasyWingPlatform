package com.easywing.platform.scm.inventory.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 系统服务配置客户端降级工厂（服务不可用时返回 503，调用方 PoliciesController 透传抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class SystemConfigClientFallbackFactory implements FallbackFactory<SystemConfigClient> {

    @Override
    public SystemConfigClient create(Throwable cause) {
        String msg = "系统服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new SystemConfigClient() {
            @Override
            public Result<Object> list() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> update(String id, Map<String, Object> entity) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
