package com.easywing.platform.scm.item.client;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * ProductionItemSkcRefClient 降级工厂
 * <p>
 * 降级返回 503，调用方按 isSuccess() 分流：删除保护采用「无法确认则拒绝删除」的保守策略。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class ProductionItemSkcRefClientFallbackFactory implements FallbackFactory<ProductionItemSkcRefClient> {

    @Override
    public ProductionItemSkcRefClient create(Throwable cause) {
        String msg = "生产域服务降级: " + (cause == null ? "未知" : cause.getClass().getSimpleName());
        return itemSkcId -> Result.fail(ScmErrorCode.SERVICE_UNAVAILABLE, msg);
    }
}
