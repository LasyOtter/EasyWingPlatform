package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 系统服务工作流客户端降级工厂（服务不可用时返回 503，调用方按 isSuccess() 分流）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class SystemWorkflowClientFallbackFactory implements FallbackFactory<SystemWorkflowClient> {

    @Override
    public SystemWorkflowClient create(Throwable cause) {
        String msg = "系统服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new SystemWorkflowClient() {
            @Override
            public Result<Object> list() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> approve(String id, Map<String, Object> request) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> audits(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> auditsByBsn(String bsnId) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> createInstance(Map<String, Object> request) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> approveBsn(String bsnId, Map<String, Object> request) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
