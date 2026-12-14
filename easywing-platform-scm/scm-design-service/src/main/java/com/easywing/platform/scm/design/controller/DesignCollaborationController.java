package com.easywing.platform.scm.design.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.DesignCollaboration;
import com.easywing.platform.scm.design.entity.DesignTask;
import com.easywing.platform.scm.design.service.DesignCollaborationService;
import com.easywing.platform.scm.design.service.DesignService;
import com.easywing.platform.scm.design.service.DesignTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设计协同 控制器（Task 30）
 * <p>
 * 协同成员评论/@提及（collaborations）与协同任务指派闭环（tasks），
 * @成员与任务指派经系统服务触发站内通知。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/designs")
@Tag(name = "设计协同")
public class DesignCollaborationController {

    private final DesignService designService;
    private final DesignCollaborationService collaborationService;
    private final DesignTaskService taskService;

    public DesignCollaborationController(DesignService designService,
                                         DesignCollaborationService collaborationService,
                                         DesignTaskService taskService) {
        this.designService = designService;
        this.collaborationService = collaborationService;
        this.taskService = taskService;
    }

    @GetMapping("/{id}/collaborations")
    @Operation(summary = "协同动态时间线（评论按时间倒序）")
    public Result<List<DesignCollaboration>> collaborations(@PathVariable String id) {
        checkDesign(id);
        return Result.ok(collaborationService.listByDsId(id));
    }

    @PostMapping("/{id}/collaborations")
    @Operation(summary = "发表评论（支持@成员触发站内通知）")
    public Result<DesignCollaboration> createCollaboration(@PathVariable String id,
                                                           @RequestBody CollaborationRequest request) {
        checkDesign(id);
        DesignCollaboration entity = new DesignCollaboration();
        entity.setDsId(id);
        entity.setMemberCode(request.memberCode());
        entity.setMemberName(request.memberName());
        entity.setContent(request.content());
        entity.setMentionUser(request.mentionUser());
        collaborationService.save(entity);
        return Result.ok(entity);
    }

    @PostMapping("/{id}/collaborations/{collabId}/reply")
    @Operation(summary = "回复评论（支持@成员）")
    public Result<DesignCollaboration> reply(@PathVariable String id,
                                             @PathVariable String collabId,
                                             @RequestBody CollaborationRequest request) {
        checkDesign(id);
        return Result.ok(collaborationService.reply(collabId, request.memberCode(),
                request.memberName(), request.content(), request.mentionUser()));
    }

    @PutMapping("/{id}/collaborations/{collabId}/read")
    @Operation(summary = "标记评论已读")
    public Result<Void> readCollaboration(@PathVariable String id,
                                          @PathVariable String collabId) {
        checkDesign(id);
        collaborationService.markRead(collabId);
        return Result.ok();
    }

    @GetMapping("/{id}/tasks")
    @Operation(summary = "协同任务列表")
    public Result<List<DesignTask>> tasks(@PathVariable String id) {
        checkDesign(id);
        return Result.ok(taskService.listByDsId(id));
    }

    @PostMapping("/{id}/tasks")
    @Operation(summary = "指派协同任务（责任人/截止时间/优先级）")
    public Result<DesignTask> createTask(@PathVariable String id, @RequestBody DesignTask entity) {
        checkDesign(id);
        entity.setId(null);
        entity.setDsId(id);
        entity.setCompleteDate(null);
        taskService.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}/tasks/{taskId}/status")
    @Operation(summary = "任务状态流转（PENDING→PROCESSING→COMPLETED）")
    public Result<Void> updateTaskStatus(@PathVariable String id,
                                         @PathVariable String taskId,
                                         @RequestParam String status) {
        checkDesign(id);
        taskService.updateStatus(taskId, status);
        return Result.ok();
    }

    /** 校验设计档案存在 */
    private void checkDesign(String id) {
        if (designService.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计管理不存在: " + id);
        }
    }

    /** 评论/回复请求体 */
    record CollaborationRequest(String memberCode, String memberName,
                                String content, String mentionUser) {}
}
