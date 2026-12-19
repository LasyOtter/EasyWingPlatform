package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.OmsCall;
import com.easywing.platform.scm.finance.entity.PosCall;
import com.easywing.platform.scm.finance.integration.OutboundConnector;
import com.easywing.platform.scm.finance.service.OmsCallService;
import com.easywing.platform.scm.finance.service.PosCallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 第三方接口 控制器（Task 95）
 * <p>
 * OMS/POS 调用日志（LOG_OmsCall/LOG_PosCall）合并查询、失败高亮（isSuccess=false）、
 * 失败重试：经 OutboundConnector 实际重发并回写调用日志（端点见 scm.integration.oms/pos.url）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/integrations")
@Tag(name = "第三方接口")
@RequiredArgsConstructor
public class IntegrationsController {

    private final OmsCallService omsCallService;
    private final PosCallService posCallService;
    private final OutboundConnector connector;

    @GetMapping
    @Operation(summary = "调用日志列表（OMS+POS 合并）")
    public Result<PageResult<CallRecord>> list(
            PageQuery query,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) Boolean success) {
        List<CallRecord> all = new ArrayList<>();
        if (!"POS".equalsIgnoreCase(channel)) {
            omsCallService
                    .list(new LambdaQueryWrapper<OmsCall>()
                            .eq(success != null, OmsCall::getIsSuccess, success)
                            .orderByDesc(OmsCall::getCreateDate))
                    .forEach(c -> all.add(new CallRecord(
                            c.getId(),
                            "OMS",
                            c.getMethod(),
                            c.getRequestContent(),
                            c.getReturnContent(),
                            c.getIsSuccess(),
                            c.getCreateDate(),
                            c.getVersion())));
        }
        if (!"OMS".equalsIgnoreCase(channel)) {
            posCallService
                    .list(new LambdaQueryWrapper<PosCall>()
                            .eq(success != null, PosCall::getIsSuccess, success)
                            .orderByDesc(PosCall::getCreateDate))
                    .forEach(c -> all.add(new CallRecord(
                            c.getId(),
                            "POS",
                            c.getMethod(),
                            c.getRequestContent(),
                            c.getReturnContent(),
                            c.getIsSuccess(),
                            c.getCreateDate(),
                            null)));
        }
        all.sort(Comparator.comparing(CallRecord::callTime, Comparator.nullsLast(Comparator.reverseOrder())));
        long from = (query.getPage() - 1) * query.getSize();
        long to = Math.min(from + query.getSize(), all.size());
        List<CallRecord> records = from >= all.size() ? List.of() : all.subList((int) from, (int) to);
        return Result.ok(PageResult.of(records, all.size()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "调用详情（请求/响应报文）")
    public Result<CallRecord> detail(@PathVariable String id) {
        OmsCall oms = omsCallService.getById(id);
        if (oms != null) {
            return Result.ok(new CallRecord(
                    oms.getId(),
                    "OMS",
                    oms.getMethod(),
                    oms.getRequestContent(),
                    oms.getReturnContent(),
                    oms.getIsSuccess(),
                    oms.getCreateDate(),
                    oms.getVersion()));
        }
        PosCall pos = posCallService.getById(id);
        if (pos != null) {
            return Result.ok(new CallRecord(
                    pos.getId(),
                    "POS",
                    pos.getMethod(),
                    pos.getRequestContent(),
                    pos.getReturnContent(),
                    pos.getIsSuccess(),
                    pos.getCreateDate(),
                    null));
        }
        throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "调用日志不存在: " + id);
    }

    @PutMapping("/{id}/retry")
    @Operation(summary = "失败调用重试（经 OutboundConnector 实际重发并回写日志）")
    public Result<Map<String, Object>> retry(@PathVariable String id) {
        OmsCall oms = omsCallService.getById(id);
        if (oms != null) {
            if (Boolean.TRUE.equals(oms.getIsSuccess())) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅失败调用可重试");
            }
            return Result.ok(doRetry("OMS", oms.getId(), oms.getMethod(), oms.getRequestContent(), (ok, resp, err) -> {
                oms.setIsSuccess(ok);
                oms.setReturnContent(ok ? resp : err);
                omsCallService.updateById(oms);
            }));
        }
        PosCall pos = posCallService.getById(id);
        if (pos != null) {
            if (Boolean.TRUE.equals(pos.getIsSuccess())) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅失败调用可重试");
            }
            return Result.ok(doRetry("POS", pos.getId(), pos.getMethod(), pos.getRequestContent(), (ok, resp, err) -> {
                pos.setIsSuccess(ok);
                pos.setReturnContent(ok ? resp : err);
                posCallService.updateById(pos);
            }));
        }
        throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "调用日志不存在: " + id);
    }

    /** 重试回调：回写成功标记与响应/错误内容 */
    private interface RetryCallback {
        void apply(boolean success, String response, String error);
    }

    /** 调用外部系统并回写日志，返回重试结果 */
    private Map<String, Object> doRetry(
            String system, String id, String method, String payload, RetryCallback callback) {
        OutboundConnector.CallResult r = connector.call(system, method, payload);
        callback.apply(r.success(), r.response(), r.error());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", id);
        out.put("system", system);
        out.put("method", method);
        out.put("success", r.success());
        if (r.success()) {
            out.put("response", r.response());
        } else {
            out.put("error", r.error());
        }
        return out;
    }

    /** OMS/POS 统一调用记录视图 */
    record CallRecord(
            String id,
            String channel,
            String method,
            String requestContent,
            String returnContent,
            Boolean success,
            java.time.LocalDateTime callTime,
            String version) {}
}
