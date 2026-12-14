package com.easywing.platform.scm.base.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 设计服务客户端降级工厂
 * <p>
 * 设计服务不可用时返回 503 降级 Result，由调用方按 {@code isSuccess()} 分流
 *（停用款式类型的 {@code hasReferencedDesign} 走 try-catch 降级放行，不阻断基础资料停用）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class DesignClientFallbackFactory implements FallbackFactory<DesignClient> {

    @Override
    public DesignClient create(Throwable cause) {
        String msg = "设计服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new DesignClient() {
            @Override
            public Result<Object> listByStyleType(String styleTypeId, long page, long size) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
