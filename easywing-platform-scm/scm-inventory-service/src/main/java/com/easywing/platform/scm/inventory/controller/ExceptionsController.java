package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.client.ProductionExceptionClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 库存异常处理 控制器（Task 68 库存侧访问层）
 * <p>
 * 异常数据源 PDC_Exception 属 scm-production-service（PENDING→PROCESSING→COMPLETED 状态机），
 * 本控制器 Feign 透传生产服务。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/inventory/exceptions")
@Tag(name = "库存异常")
public class ExceptionsController {

    private final ProductionExceptionClient exceptionClient;

    public ExceptionsController(ProductionExceptionClient exceptionClient) {
        this.exceptionClient = exceptionClient;
    }

    @GetMapping
    @Operation(summary = "异常列表（Feign 透传 PDC_Exception）")
    public Result<Object> list() {
        return passThrough(exceptionClient.list(null), "异常列表查询失败");
    }

    @PostMapping
    @Operation(summary = "登记异常（Feign 透传 PDC_Exception）")
    public Result<Object> create(@RequestBody Map<String, Object> entity) {
        return passThrough(exceptionClient.create(entity), "异常登记失败");
    }

    @PutMapping("/{id}/handle")
    @Operation(summary = "处理异常（Feign 透传生产侧状态机）")
    public Result<Object> handle(@PathVariable String id, @RequestBody Map<String, Object> request) {
        return passThrough(exceptionClient.handle(id, request), "异常处理失败");
    }

    /** 透传远端结果，失败转业务异常 */
    private Result<Object> passThrough(Result<Object> remote, String failMsg) {
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, failMsg + ": " + remote.getMessage());
        }
        return remote;
    }
}
