package com.easywing.platform.scm.finance.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 采购服务供应商客户端降级工厂（服务不可用时返回 503，合同签订校验抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class PurchaseVendorClientFallbackFactory implements FallbackFactory<PurchaseVendorClient> {

    @Override
    public PurchaseVendorClient create(Throwable cause) {
        String msg = "采购服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new PurchaseVendorClient() {
            @Override
            public Result<Object> list() {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }

            @Override
            public Result<Object> detail(String id) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
