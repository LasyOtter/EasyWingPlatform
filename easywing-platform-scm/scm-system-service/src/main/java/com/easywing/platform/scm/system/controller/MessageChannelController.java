package com.easywing.platform.scm.system.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.MessageChannelConfig;
import com.easywing.platform.scm.system.entity.MessageSendLog;
import com.easywing.platform.scm.system.service.MessageChannelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * 消息推送渠道 控制器（扩展需求 9）
 * <p>
 * 注意：`/api/v1/notifications` 已被 SYS_Notice 通知中心占用，
 * 渠道配置与发送日志使用 `/api/v1/notifications/channels`、`/send-logs` 子路径。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "消息推送渠道")
public class MessageChannelController {

    private final MessageChannelService service;

    public MessageChannelController(MessageChannelService service) {
        this.service = service;
    }

    @GetMapping("/channels")
    @Operation(summary = "渠道列表（密钥脱敏）")
    public Result<List<Map<String, Object>>> channels() {
        return Result.ok(service.listChannels());
    }

    @GetMapping("/channels/{id}")
    @Operation(summary = "渠道详情（密钥脱敏）")
    public Result<Map<String, Object>> channel(@PathVariable String id) {
        return service.listChannels().stream()
                .filter(c -> id.equals(c.get("id")))
                .findFirst()
                .map(Result::ok)
                .orElseThrow(() -> new BizException(ErrorCode.RESOURCE_NOT_FOUND, "渠道配置不存在: " + id));
    }

    @PostMapping("/channels")
    @Operation(summary = "新增渠道（同类型同账号唯一）")
    public Result<MessageChannelConfig> createChannel(@RequestBody MessageChannelConfig c) {
        c.setId(null);
        return Result.ok(service.saveChannel(c));
    }

    @PutMapping("/channels/{id}")
    @Operation(summary = "更新渠道（未传密钥则保留原值）")
    public Result<MessageChannelConfig> updateChannel(@PathVariable String id,
                                                      @RequestBody MessageChannelConfig c) {
        c.setId(id);
        return Result.ok(service.updateChannel(c));
    }

    @DeleteMapping("/channels/{id}")
    @Operation(summary = "删除渠道（启用中拒绝）")
    public Result<Void> deleteChannel(@PathVariable String id) {
        service.deleteChannel(id);
        return Result.ok();
    }

    @PostMapping("/channels/{id}/test")
    @Operation(summary = "测试发送（校验账号/密钥完整性）")
    public Result<Map<String, Object>> testChannel(@PathVariable String id) {
        return Result.ok(service.testChannel(id));
    }

    @PostMapping("/channels/{id}/enable")
    @Operation(summary = "启用渠道（须测试通过）")
    public Result<Void> enableChannel(@PathVariable String id) {
        service.enableChannel(id);
        return Result.ok();
    }

    @PostMapping("/channels/{id}/disable")
    @Operation(summary = "停用渠道")
    public Result<Void> disableChannel(@PathVariable String id) {
        service.disableChannel(id);
        return Result.ok();
    }

    @GetMapping("/send-logs")
    @Operation(summary = "发送日志（按渠道/状态/接收人筛选）")
    public Result<List<MessageSendLog>> sendLogs(@RequestParam(required = false) String channelType,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(required = false) String receiver,
                                                 @RequestParam(defaultValue = "100") Integer limit) {
        return Result.ok(service.listLogs(channelType, status, receiver, limit));
    }

    @PostMapping("/send-logs/{id}/retry")
    @Operation(summary = "重试发送（连续失败 3 次标记需人工处理）")
    public Result<Map<String, Object>> retry(@PathVariable String id) {
        return Result.ok(service.retry(id));
    }
}
