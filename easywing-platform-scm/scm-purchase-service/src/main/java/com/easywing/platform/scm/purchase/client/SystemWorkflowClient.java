package com.easywing.platform.scm.purchase.client;

import com.easywing.platform.scm.common.api.Result;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 系统服务 工作流客户端（SYS_FlowConfig）
 * <p>
 * 供采购审批（Task 45）联动系统服务 /api/v1/workflows 流程发布/审批。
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

    @GetMapping("/api/v1/workflows")
    Result<Object> list();

    @GetMapping("/api/v1/workflows/{id}")
    Result<Object> detail(@PathVariable("id") String id);

    @PutMapping("/api/v1/workflows/{id}/approve")
    Result<Object> approve(@PathVariable("id") String id, @RequestBody Map<String, Object> request);

    @GetMapping("/api/v1/workflows/{id}/audits")
    Result<Object> audits(@PathVariable("id") String id);

    /** 按业务单据 id 查审批记录（审批中心 /api/v1/workflows/audits?bsnId=） */
    @GetMapping("/api/v1/workflows/audits")
    Result<Object> auditsByBsn(@RequestParam("bsnId") String bsnId);

    @PostMapping("/api/v1/workflows/instance")
    Result<Object> createInstance(@RequestBody Map<String, Object> request);

    @PostMapping("/api/v1/workflows/instance/{bsnId}/approve")
    Result<Object> approveBsn(@PathVariable("bsnId") String bsnId, @RequestBody Map<String, Object> request);
}
