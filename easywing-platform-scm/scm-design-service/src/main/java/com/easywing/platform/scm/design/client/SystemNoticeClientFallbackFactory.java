package com.easywing.platform.scm.design.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 系统服务通知客户端降级工厂
 * <p>
 * 通知服务不可用时返回 503；调用方 notifyAssignee/notifyMention 的 try-catch 在 {@code isSuccess()=false} 时不 publish，主流程继续。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class SystemNoticeClientFallbackFactory implements FallbackFactory<SystemNoticeClient> {

    @Override
    public SystemNoticeClient create(Throwable cause) {
        String msg = "系统服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new SystemNoticeClient() {
            @Override
            public Result<Object> create(Map<String, Object> notice) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> publish(Object id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
