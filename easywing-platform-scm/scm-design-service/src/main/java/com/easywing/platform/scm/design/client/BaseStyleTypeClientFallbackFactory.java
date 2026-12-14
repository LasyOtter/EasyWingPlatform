package com.easywing.platform.scm.design.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 基础资料服务款式类型客户端降级工厂
 * <p>
 * 基础服务不可用时返回 503；调用方 DesignController.checkStyleTypeEnabled 的 try-catch 在 {@code isSuccess()=false} 时降级放行（不阻断设计建档）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class BaseStyleTypeClientFallbackFactory implements FallbackFactory<BaseStyleTypeClient> {

    @Override
    public BaseStyleTypeClient create(Throwable cause) {
        String msg = "基础资料服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new BaseStyleTypeClient() {
            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
