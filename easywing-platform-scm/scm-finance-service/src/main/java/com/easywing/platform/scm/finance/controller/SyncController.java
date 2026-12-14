package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.TransitSynToOms;
import com.easywing.platform.scm.finance.integration.OutboundConnector;
import com.easywing.platform.scm.finance.service.TransitSynToOmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据同步 控制器（Task 96）
 * <p>
 * 同步任务（LOG_TransitSynToOms）：状态机 PENDING→SYNCING→SUCCESS/FAILED，
 * 失败可重试：经 OutboundConnector 实际推送 OMS 并回写同步状态与返回报文。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/integrations/sync")
@Tag(name = "数据同步")
@RequiredArgsConstructor
public class SyncController {

    public static final String PENDING = "PENDING";
    public static final String SYNCING = "SYNCING";
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";

    private final TransitSynToOmsService service;
    private final OutboundConnector connector;

    @GetMapping
    @Operation(summary = "同步任务列表（按状态筛选）")
    public Result<PageResult<TransitSynToOms>> list(PageQuery query,
                                                    @RequestParam(required = false) String status,
                                                    @RequestParam(required = false) String dsId) {
        LambdaQueryWrapper<TransitSynToOms> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(status), TransitSynToOms::getSynStatus, status)
                .eq(StringUtils.hasText(dsId), TransitSynToOms::getDsId, dsId)
                .orderByDesc(TransitSynToOms::getSynDate);
        Page<TransitSynToOms> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "同步明细（同批次同设计号行）")
    public Result<List<TransitSynToOms>> lines(@PathVariable String id) {
        TransitSynToOms head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "同步记录不存在: " + id);
        }
        return Result.ok(service.lambdaQuery()
                .eq(TransitSynToOms::getDsId, head.getDsId())
                .orderByDesc(TransitSynToOms::getSynDate)
                .list());
    }

    @PutMapping("/{id}/retry")
    @Operation(summary = "失败重试（经 OutboundConnector 实际推送 OMS 并回写状态）")
    public Result<Map<String, Object>> retry(@PathVariable String id) {
        TransitSynToOms exist = service.getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "同步记录不存在: " + id);
        }
        if (!FAILED.equals(exist.getSynStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅失败记录可重试");
        }

        // 置为同步中
        service.lambdaUpdate().eq(TransitSynToOms::getId, id)
                .set(TransitSynToOms::getSynStatus, SYNCING)
                .set(TransitSynToOms::getSynDate, LocalDateTime.now())
                .set(TransitSynToOms::getSynLog, "重试推送中")
                .update();

        OutboundConnector.CallResult r = connector.call("OMS", "transit.sync", exist.getToOmsContent());

        String status = r.success() ? SUCCESS : FAILED;
        service.lambdaUpdate().eq(TransitSynToOms::getId, id)
                .set(TransitSynToOms::getSynStatus, status)
                .set(TransitSynToOms::getSynDate, LocalDateTime.now())
                .set(TransitSynToOms::getSynLog, r.success()
                        ? "推送成功" : "推送失败: " + r.error())
                .set(TransitSynToOms::getOmsReturnContent, r.success() ? r.response() : r.error())
                .update();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", id);
        out.put("status", status);
        out.put("success", r.success());
        if (r.success()) {
            out.put("response", r.response());
        } else {
            out.put("error", r.error());
        }
        return Result.ok(out);
    }
}
