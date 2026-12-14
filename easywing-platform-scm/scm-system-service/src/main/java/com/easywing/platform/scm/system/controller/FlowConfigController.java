package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.AuditHis;
import com.easywing.platform.scm.system.entity.FlowConfig;
import com.easywing.platform.scm.system.service.AuditHisService;
import com.easywing.platform.scm.system.service.FlowConfigService;
import com.easywing.platform.scm.system.service.impl.FlowConfigServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 工作流 控制器（Task 87 审批中心 + Task 88 工作流配置）
 * <p>
 * 流程定义 CRUD + 发布/停用 + 审批（通过/驳回，驳回意见必填）+ 审批历史时间线。
 * 各业务单据接入审批流（自动触发 FlowConfig）待 Feign 集成。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/workflows")
@Tag(name = "工作流")
public class FlowConfigController {

    private final FlowConfigService service;
    private final AuditHisService auditHisService;

    public FlowConfigController(FlowConfigService service, AuditHisService auditHisService) {
        this.service = service;
        this.auditHisService = auditHisService;
    }

    @GetMapping
    @Operation(summary = "流程定义列表")
    public Result<PageResult<FlowConfig>> list(PageQuery query,
                                               @RequestParam(required = false) String flag) {
        LambdaQueryWrapper<FlowConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(flag), FlowConfig::getFlag, flag)
                .orderByDesc(FlowConfig::getCreatedOn);
        Page<FlowConfig> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "流程定义详情")
    public Result<FlowConfig> detail(@PathVariable Integer id) {
        FlowConfig entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "流程定义不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新建流程定义（草稿）")
    public Result<FlowConfig> create(@RequestBody FlowConfig entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新流程定义（已发布需先停用）")
    public Result<FlowConfig> update(@PathVariable Integer id, @RequestBody FlowConfig entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "流程定义不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布流程（完整性校验 + 版本递增）")
    @PreAuthorize("@authz.allow('system:workflow:publish')")
    public Result<Void> publish(@PathVariable Integer id) {
        service.publish(id);
        return Result.ok();
    }

    @PostMapping("/{id}/disable")
    @Operation(summary = "停用流程")
    public Result<Void> disable(@PathVariable Integer id) {
        service.disable(id);
        return Result.ok();
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "审批（通过/驳回）")
    @PreAuthorize("@authz.allow('system:workflow:approve')")
    public Result<Void> approve(@PathVariable Integer id, @RequestBody ApproveRequest request) {
        service.approve(id, request.pass(), request.opinion(), request.user());
        return Result.ok();
    }

    @PostMapping("/instance")
    @Operation(summary = "启动审批实例（按流程编码+业务单据，复用 AuditHis 作实例）")
    public Result<FlowConfig> startInstance(@RequestBody StartInstanceRequest request) {
        return Result.ok(service.startApproval(request.flowCode(), request.bsnId(), request.bsnType(), request.user()));
    }

    @PostMapping("/instance/{bsnId}/approve")
    @Operation(summary = "按业务单据推进审批（通过/驳回，返回是否到末级）")
    public Result<Map<String, Object>> approveInstance(@PathVariable String bsnId, @RequestBody ApproveBsnRequest request) {
        return Result.ok(service.approveBsn(bsnId, request.pass(), request.opinion(), request.user()));
    }

    @GetMapping("/{id}/audits")
    @Operation(summary = "审批历史时间线")
    public Result<List<AuditHis>> audits(@PathVariable Integer id) {
        return Result.ok(auditHisService.lambdaQuery()
                .eq(AuditHis::getBsnId, String.valueOf(id))
                .orderByDesc(AuditHis::getCreateDate)
                .list());
    }

    @GetMapping("/audits")
    @Operation(summary = "审批中心-待办/已办（按单据/结果筛选）")
    public Result<PageResult<AuditHis>> auditList(PageQuery query,
                                                  @RequestParam(required = false) String bsnId,
                                                  @RequestParam(required = false) String auditFlag) {
        LambdaQueryWrapper<AuditHis> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(bsnId), AuditHis::getBsnId, bsnId)
                .eq(StringUtils.hasText(auditFlag), AuditHis::getAuditFlag, auditFlag)
                .orderByDesc(AuditHis::getCreateDate);
        Page<AuditHis> page = auditHisService.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（仅草稿）")
    public Result<Void> delete(@PathVariable Integer id) {
        FlowConfig exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "流程定义不存在: " + id);
        }
        if (FlowConfigServiceImpl.PUBLISHED.equals(exist.getFlag())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已发布流程不可删除，请先停用");
        }
        service.removeById(id);
        return Result.ok();
    }

    /** 审批请求体 */
    record ApproveRequest(Boolean pass, String opinion, String user) {}

    /** 启动审批实例请求体 */
    record StartInstanceRequest(String flowCode, String bsnId, String bsnType, String user) {}

    /** 按单据审批请求体 */
    record ApproveBsnRequest(Boolean pass, String opinion, String user) {}
}
