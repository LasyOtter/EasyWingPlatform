package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.InvWarning;
import com.easywing.platform.scm.inventory.service.InvWarningService;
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

/**
 * 库存预警 控制器（Task 62）
 * <p>
 * 状态机：PENDING(待处理) -> CONFIRMED(已确认) -> HANDLED(已处理)。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/warnings")
@Tag(name = "库存预警")
public class InvWarningController {

    private final InvWarningService service;

    public InvWarningController(InvWarningService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页，可按状态/类型/级别筛选）")
    public Result<PageResult<InvWarning>> list(
            PageQuery query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String warningType,
            @RequestParam(required = false) String warningLevel) {
        LambdaQueryWrapper<InvWarning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, InvWarning::getStatus, status)
                .eq(warningType != null, InvWarning::getWarningType, warningType)
                .eq(warningLevel != null, InvWarning::getWarningLevel, warningLevel)
                .orderByDesc(InvWarning::getCreateDate);
        Page<InvWarning> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<InvWarning> detail(@PathVariable String id) {
        InvWarning entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存预警不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping("/generate")
    @Operation(summary = "扫描安全库存生成预警（返回生成条数）")
    public Result<Integer> generate() {
        return Result.ok(service.generate());
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "确认：PENDING -> CONFIRMED")
    public Result<Void> confirm(@PathVariable String id) {
        service.confirm(id);
        return Result.ok();
    }

    @PutMapping("/{id}/handle")
    @Operation(summary = "处理：-> HANDLED（处理方式与说明必填）")
    public Result<Void> handle(@PathVariable String id, @RequestBody HandleRequest request) {
        service.handle(id, request.method(), request.desc());
        return Result.ok();
    }

    /** 处理请求体 */
    record HandleRequest(String method, String desc) {}
}
