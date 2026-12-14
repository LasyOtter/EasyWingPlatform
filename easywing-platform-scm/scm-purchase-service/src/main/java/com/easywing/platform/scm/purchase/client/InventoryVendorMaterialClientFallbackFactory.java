package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 库存服务供应商物料客户端降级工厂（服务不可用时返回 503，PortalSupplierController 抛 BizException）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class InventoryVendorMaterialClientFallbackFactory implements FallbackFactory<InventoryVendorMaterialClient> {

    @Override
    public InventoryVendorMaterialClient create(Throwable cause) {
        String msg = "库存服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return new InventoryVendorMaterialClient() {
            @Override
            public Result<Object> list(String vdId) {
                return Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
            }
        };
    }
}
