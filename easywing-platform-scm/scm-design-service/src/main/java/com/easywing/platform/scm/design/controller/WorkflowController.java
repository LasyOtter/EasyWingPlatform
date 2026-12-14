package com.easywing.platform.scm.design.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.client.SystemWorkflowClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 审批管理 控制器（Task 29）
 * <p>
 * 多级审批依赖系统服务 SYS_FlowConfig（/api/v1/workflows），本控制器 Feign 透传：
 * nodes 查询流程配置（含 level/curLevel/auditStatus），approve/reject 推进审批
 * （reject 驳回意见必填）；审批通过后由系统服务 AuditHis 记录留痕。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/workflows")
@Tag(name = "审批管理")
public class WorkflowController {

    private final SystemWorkflowClient workflowClient;

    public WorkflowController(SystemWorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    @GetMapping("/{id}/nodes")
    @Operation(summary = "审批流转节点（Feign 查询 SYS_FlowConfig 流程配置）")
    public Result<Object> nodes(@PathVariable String id) {
        return passThrough(workflowClient.detail(id), "流程配置查询失败");
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审批通过（Feign 推进 SYS_FlowConfig 审批）")
    public Result<Object> approve(@PathVariable String id) {
        Map<String, Object> request = new HashMap<>();
        request.put("pass", true);
        request.put("user", "");
        return passThrough(workflowClient.approve(id, request), "审批通过操作失败");
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审批驳回（驳回意见必填，Feign 推进 SYS_FlowConfig）")
    public Result<Object> reject(@PathVariable String id, @RequestBody RejectRequest request) {
        if (!StringUtils.hasText(request.opinion())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回意见必填");
        }
        Map<String, Object> body = new HashMap<>();
        body.put("pass", false);
        body.put("opinion", request.opinion());
        body.put("user", "");
        return passThrough(workflowClient.approve(id, body), "审批驳回操作失败");
    }

    /** 透传远端结果，失败转业务异常 */
    private Result<Object> passThrough(Result<Object> remote, String failMsg) {
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, failMsg + ": " + remote.getMessage());
        }
        return remote;
    }

    /** 驳回请求体 */
    record RejectRequest(String opinion) {}
}
