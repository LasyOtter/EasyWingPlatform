package com.easywing.platform.scm.design.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 系统服务 工作流客户端（SYS_FlowConfig）
 * <p>
 * 供设计审批（Task 29）查询流程配置与推进审批（approve 支持通过/驳回）；
 * 并供 BOM 版本审批（Task 25）按业务单据启动/推进审批实例。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@FeignClient(
        contextId = "systemWorkflowClient",
        name = "scm-system-service",
        url = "${scm.services.system-url}",
        fallbackFactory = SystemWorkflowClientFallbackFactory.class)
public interface SystemWorkflowClient {

    @GetMapping("/api/v1/workflows/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PutMapping("/api/v1/workflows/{id}/approve")
    Result<Object> approve(@PathVariable("id") String id, @RequestBody Map<String, Object> request);

    @GetMapping("/api/v1/workflows/{id}/audits")
    Result<Object> audits(@PathVariable("id") String id);

    @PostMapping("/api/v1/workflows/instance")
    Result<Object> createInstance(@RequestBody Map<String, Object> request);

    @PostMapping("/api/v1/workflows/instance/{bsnId}/approve")
    Result<Object> approveBsn(@PathVariable("bsnId") String bsnId, @RequestBody Map<String, Object> request);
}
