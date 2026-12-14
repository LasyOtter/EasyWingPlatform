package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 设计服务供应商物料报价客户端降级工厂（服务不可用时返回 503，InquiryController 比价/定标抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class DesignVendorPriceClientFallbackFactory implements FallbackFactory<DesignVendorPriceClient> {

    @Override
    public DesignVendorPriceClient create(Throwable cause) {
        String msg = "设计服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new DesignVendorPriceClient() {
            @Override
            public Result<Object> list(String vdId, String mtrCodeId) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> create(Map<String, Object> entity) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
