package com.easywing.platform.scm.design.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 系统服务 消息通知客户端（SYS_Notice）
 * <p>
 * 供设计协同（Task 30）在 @成员与任务指派时创建并发布站内通知；
 * 通知失败不阻断协同主流程，调用方自行降级。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "systemNoticeClient",
        name = "scm-system-service",
        url = "${scm.services.system-url}",
        fallbackFactory = SystemNoticeClientFallbackFactory.class)
public interface SystemNoticeClient {

    @PostMapping("/api/v1/notifications")
    Result<Object> create(@RequestBody Map<String, Object> notice);

    @PostMapping("/api/v1/notifications/{id}/publish")
    Result<Object> publish(@PathVariable("id") Object id);
}
