package com.easywing.platform.scm.purchase.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.ProductionReturnClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 采购退货 控制器（Task 53）
 * <p>
 * 退货数据源 PDC_StorageReturnHeader 属 scm-production-service（/api/v1/returns 已实现
 * DRAFT -> PENDING -> OUTBOUNDED -> COMPLETED 状态机），本控制器为采购侧访问层，
 * Feign 透传生产服务。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/returns")
@Tag(name = "采购退货")
public class ReturnsController {

    private final ProductionReturnClient returnClient;

    public ReturnsController(ProductionReturnClient returnClient) {
        this.returnClient = returnClient;
    }

    @GetMapping
    @Operation(summary = "退货列表（Feign 透传 PDC_StorageReturnHeader）")
    public Result<Object> list() {
        return passThrough(returnClient.list(), "退货列表查询失败");
    }

    @GetMapping("/{id}")
    @Operation(summary = "退货详情（Feign 透传 PDC_StorageReturnHeader）")
    public Result<Object> detail(@PathVariable String id) {
        return passThrough(returnClient.detail(id), "退货详情查询失败");
    }

    @PostMapping
    @Operation(summary = "新建退货（Feign 透传 PDC_StorageReturnHeader）")
    public Result<Object> create(@RequestBody Map<String, Object> entity) {
        return passThrough(returnClient.create(entity), "退货单创建失败");
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交（Feign 透传生产侧状态机）")
    public Result<Object> submit(@PathVariable String id) {
        return passThrough(returnClient.submit(id), "退货提交失败");
    }

    @PostMapping("/{id}/audit")
    @Operation(summary = "审核出库（Feign 透传生产侧状态机）")
    public Result<Object> audit(@PathVariable String id) {
        return passThrough(returnClient.audit(id), "退货审核失败");
    }

    @PostMapping("/{id}/outbound")
    @Operation(summary = "出库完成（Feign 透传生产侧状态机）")
    public Result<Object> outbound(@PathVariable String id) {
        return passThrough(returnClient.outbound(id), "退货出库失败");
    }

    /** 透传远端结果，失败转业务异常 */
    private Result<Object> passThrough(Result<Object> remote, String failMsg) {
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, failMsg + ": " + remote.getMessage());
        }
        return remote;
    }
}
