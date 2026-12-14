package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.ReportSchedule;
import com.easywing.platform.scm.system.entity.ReportTemplate;
import com.easywing.platform.scm.system.mapper.ReportScheduleMapper;
import com.easywing.platform.scm.system.service.ReportCenterService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 报表模板中心 控制器（扩展需求 8）
 * <p>
 * 模板与定时任务 CRUD、启停、字段候选、手工触发；停用模板联动暂停关联任务。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "报表模板中心")
public class ReportCenterController {

    private final ReportCenterService service;
    private final ReportScheduleMapper scheduleMapper;

    public ReportCenterController(ReportCenterService service, ReportScheduleMapper scheduleMapper) {
        this.service = service;
        this.scheduleMapper = scheduleMapper;
    }

    // ------------------------------------------------------------------ 模板

    @GetMapping("/templates")
    @Operation(summary = "模板列表（分页，可按状态/类型筛选）")
    public Result<PageResult<ReportTemplate>> templates(PageQuery query,
                                                        @RequestParam(required = false) String status,
                                                        @RequestParam(required = false) String reportType) {
        LambdaQueryWrapper<ReportTemplate> w = new LambdaQueryWrapper<>();
        w.eq(StringUtils.hasText(status), ReportTemplate::getStatus, status)
                .eq(StringUtils.hasText(reportType), ReportTemplate::getReportType, reportType)
                .orderByDesc(ReportTemplate::getCreateDate);
        Page<ReportTemplate> page = service.page(query.toPage(), w);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/templates/{id}")
    @Operation(summary = "模板详情")
    public Result<ReportTemplate> templateDetail(@PathVariable String id) {
        ReportTemplate t = service.getById(id);
        if (t == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "报表模板不存在: " + id);
        }
        return Result.ok(t);
    }

    @PostMapping("/templates")
    @Operation(summary = "新建模板（名称唯一，编码自动生成）")
    public Result<ReportTemplate> createTemplate(@RequestBody ReportTemplate t) {
        t.setId(null);
        return Result.ok(service.saveTemplate(t));
    }

    @PutMapping("/templates/{id}")
    @Operation(summary = "更新模板")
    public Result<ReportTemplate> updateTemplate(@PathVariable String id, @RequestBody ReportTemplate t) {
        t.setId(id);
        return Result.ok(service.updateTemplate(t));
    }

    @DeleteMapping("/templates/{id}")
    @Operation(summary = "删除模板（启用中或被任务引用时拒绝）")
    public Result<Void> deleteTemplate(@PathVariable String id) {
        service.deleteTemplate(id);
        return Result.ok();
    }

    @PostMapping("/templates/{id}/enable")
    @Operation(summary = "启用模板（字段配置须完整）")
    public Result<Void> enableTemplate(@PathVariable String id) {
        service.enableTemplate(id);
        return Result.ok();
    }

    @PostMapping("/templates/{id}/disable")
    @Operation(summary = "停用模板（关联任务一并暂停）")
    public Result<Void> disableTemplate(@PathVariable String id) {
        service.disableTemplate(id);
        return Result.ok();
    }

    @GetMapping("/templates/fields")
    @Operation(summary = "可用字段（按数据源）")
    public Result<List<Map<String, String>>> fields(@RequestParam String dataSource) {
        return Result.ok(service.availableFields(dataSource));
    }

    // ------------------------------------------------------------------ 定时任务

    @GetMapping("/schedules")
    @Operation(summary = "定时任务列表（分页）")
    public Result<PageResult<ReportSchedule>> schedules(PageQuery query,
                                                        @RequestParam(required = false) String templateId,
                                                        @RequestParam(required = false) String status) {
        LambdaQueryWrapper<ReportSchedule> w = new LambdaQueryWrapper<>();
        w.eq(StringUtils.hasText(templateId), ReportSchedule::getTemplateId, templateId)
                .eq(StringUtils.hasText(status), ReportSchedule::getStatus, status)
                .orderByDesc(ReportSchedule::getCreateDate);
        Page<ReportSchedule> page = scheduleMapper.selectPage(query.toPage(), w);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/schedules/{id}")
    @Operation(summary = "任务详情")
    public Result<ReportSchedule> scheduleDetail(@PathVariable String id) {
        ReportSchedule s = scheduleMapper.selectById(id);
        if (s == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "定时任务不存在: " + id);
        }
        return Result.ok(s);
    }

    @PostMapping("/schedules")
    @Operation(summary = "新建定时任务（须关联已启用模板）")
    public Result<ReportSchedule> createSchedule(@RequestBody ReportSchedule s) {
        s.setId(null);
        return Result.ok(service.saveSchedule(s));
    }

    @PutMapping("/schedules/{id}")
    @Operation(summary = "更新定时任务")
    public Result<ReportSchedule> updateSchedule(@PathVariable String id, @RequestBody ReportSchedule s) {
        s.setId(id);
        return Result.ok(service.updateSchedule(s));
    }

    @DeleteMapping("/schedules/{id}")
    @Operation(summary = "删除定时任务")
    public Result<Void> deleteSchedule(@PathVariable String id) {
        service.deleteSchedule(id);
        return Result.ok();
    }

    @PostMapping("/schedules/{id}/enable")
    @Operation(summary = "启用任务（重新计算下次执行时间）")
    public Result<Void> enableSchedule(@PathVariable String id) {
        service.enableSchedule(id);
        return Result.ok();
    }

    @PostMapping("/schedules/{id}/disable")
    @Operation(summary = "停用任务")
    public Result<Void> disableSchedule(@PathVariable String id) {
        service.disableSchedule(id);
        return Result.ok();
    }

    @PostMapping("/schedules/{id}/trigger")
    @Operation(summary = "手动触发（立即生成并推送）")
    public Result<Map<String, Object>> trigger(@PathVariable String id) {
        return Result.ok(service.triggerSchedule(id, true));
    }
}
