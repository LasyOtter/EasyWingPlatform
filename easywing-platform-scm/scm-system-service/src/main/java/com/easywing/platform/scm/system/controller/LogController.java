package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.LoginLog;
import com.easywing.platform.scm.system.entity.OperateLog;
import com.easywing.platform.scm.system.mapper.LogQueryMapper;
import com.easywing.platform.scm.system.service.LoginLogService;
import com.easywing.platform.scm.system.service.OperateLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作/登录日志 控制器（Task 90）
 * <p>
 * 日志数据只读：按操作人/模块/时间/IP 筛选，登录失败记录高亮（isSuccess=false 由调用方标注）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/logs")
@Tag(name = "操作日志")
public class LogController {

    private final OperateLogService operateLogService;
    private final LoginLogService loginLogService;
    private final com.easywing.platform.scm.system.service.ProcessLogService processLogService;
    private final LogQueryMapper logQueryMapper;

    public LogController(
            OperateLogService operateLogService,
            LoginLogService loginLogService,
            com.easywing.platform.scm.system.service.ProcessLogService processLogService,
            LogQueryMapper logQueryMapper) {
        this.operateLogService = operateLogService;
        this.loginLogService = loginLogService;
        this.processLogService = processLogService;
        this.logQueryMapper = logQueryMapper;
    }

    @GetMapping("/operations")
    @Operation(summary = "操作日志列表")
    public Result<PageResult<OperateLog>> operations(
            PageQuery query,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        LambdaQueryWrapper<OperateLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(userName), OperateLog::getUserName, userName)
                .eq(StringUtils.hasText(type), OperateLog::getType, type)
                .ge(from != null, OperateLog::getCreatedOn, from)
                .le(to != null, OperateLog::getCreatedOn, to)
                .orderByDesc(OperateLog::getCreatedOn);
        Page<OperateLog> page = operateLogService.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/operations/{id}")
    @Operation(summary = "操作日志详情")
    public Result<OperateLog> detail(@PathVariable Integer id) {
        OperateLog entity = operateLogService.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "操作日志不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/operations/login")
    @Operation(summary = "登录日志列表")
    public Result<PageResult<LoginLog>> logins(
            PageQuery query,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String loginIP,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(userName), LoginLog::getUserName, userName)
                .eq(StringUtils.hasText(loginIP), LoginLog::getLoginIP, loginIP)
                .ge(from != null, LoginLog::getLoginDate, from)
                .le(to != null, LoginLog::getLoginDate, to)
                .orderByDesc(LoginLog::getLoginDate);
        Page<LoginLog> page = loginLogService.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    /** 系统日志（原 Admin3/log/SysLog，数据源 SYS_ProcessLog） */
    @GetMapping("/sys")
    @Operation(summary = "系统日志列表（SYS_ProcessLog）")
    public Result<PageResult<com.easywing.platform.scm.system.entity.ProcessLog>> sysLogs(PageQuery query) {
        LambdaQueryWrapper<com.easywing.platform.scm.system.entity.ProcessLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(com.easywing.platform.scm.system.entity.ProcessLog::getId);
        Page<com.easywing.platform.scm.system.entity.ProcessLog> page = processLogService.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    /** 文档查看日志（原 Admin3/log/DocLog）：查看记录 + 文档标题 + 页面名称 */
    @GetMapping("/doc-view")
    @Operation(summary = "文档查看日志列表（标题/页面名回填）")
    public Result<PageResult<java.util.Map<String, Object>>> docViewLogs(
            PageQuery query, @RequestParam(required = false) String pageCode) {
        String code = StringUtils.hasText(pageCode) ? pageCode.trim() : null;
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = logQueryMapper.countDocViewLogs(code);
        java.util.List<java.util.Map<String, Object>> rows =
                logQueryMapper.selectDocViewLogs(code, pageSize, (pageNum - 1) * pageSize);
        return Result.ok(PageResult.of(rows, total));
    }

    /** 通知查看日志（原 Admin3/log/NoticeLog）：查看记录 + 通知标题 */
    @GetMapping("/notice-view")
    @Operation(summary = "通知查看日志列表（标题回填）")
    public Result<PageResult<java.util.Map<String, Object>>> noticeViewLogs(
            PageQuery query, @RequestParam(required = false) Integer noticeId) {
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = logQueryMapper.countNoticeViewLogs(noticeId);
        java.util.List<java.util.Map<String, Object>> rows =
                logQueryMapper.selectNoticeViewLogs(noticeId, pageSize, (pageNum - 1) * pageSize);
        return Result.ok(PageResult.of(rows, total));
    }
}
