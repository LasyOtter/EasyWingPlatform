package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.SkcPoTrace;
import com.easywing.platform.scm.inventory.mapper.SkcPoTraceMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 采购生产进度跟踪 控制器（Task 76）
 * <p>
 * 以 SKC 维度跟踪（WARN_SkcPoTrace）：按采购单（dsId）查询技术样接收进度，
 * 未记录技术样接收时间的 SKC 标记预警。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "进度跟踪")
public class TrackingController {

    private final SkcPoTraceMapper skcPoTraceMapper;

    public TrackingController(SkcPoTraceMapper skcPoTraceMapper) {
        this.skcPoTraceMapper = skcPoTraceMapper;
    }

    @GetMapping("/{id}/tracking")
    @Operation(summary = "采购单 SKC 进度跟踪（正常/预警）")
    public Result<List<TraceRecord>> tracking(@PathVariable String id) {
        List<SkcPoTrace> traces = skcPoTraceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SkcPoTrace>()
                        .eq(SkcPoTrace::getDsId, id));
        return Result.ok(traces.stream()
                .map(t -> new TraceRecord(
                        t.getId(),
                        t.getColorId(),
                        t.getTecSampleReceiveDate(),
                        t.getTecSampleReceiveDate() == null ? "预警" : "正常"))
                .toList());
    }

    /** SKC 跟踪视图 */
    record TraceRecord(String id, String colorId, java.time.LocalDateTime tecSampleReceiveDate, String status) {}
}
