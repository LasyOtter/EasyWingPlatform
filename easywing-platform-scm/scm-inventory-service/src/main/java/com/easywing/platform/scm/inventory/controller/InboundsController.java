package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.client.ProductionStorageOrderClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 入库管理 控制器（Task 55 库存侧访问层）
 * <p>
 * 入库数据源 PDC_StorageOrderHeader 属 scm-production-service，
 * 本控制器 Feign 透传生产服务；入库确认=回写单据状态 CONFIRMED。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/inventory/inbounds")
@Tag(name = "入库管理")
public class InboundsController {

    private final ProductionStorageOrderClient storageOrderClient;

    public InboundsController(ProductionStorageOrderClient storageOrderClient) {
        this.storageOrderClient = storageOrderClient;
    }

    @GetMapping
    @Operation(summary = "入库单列表（Feign 透传 PDC_StorageOrderHeader）")
    public Result<Object> list() {
        return passThrough(storageOrderClient.list(), "入库单列表查询失败");
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "入库确认（Feign 回写生产侧单据状态 CONFIRMED）")
    public Result<Object> confirm(@PathVariable String id) {
        return passThrough(storageOrderClient.update(id, Map.of("att4", "CONFIRMED")), "入库确认失败");
    }

    /** 透传远端结果，失败转业务异常 */
    private Result<Object> passThrough(Result<Object> remote, String failMsg) {
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, failMsg + ": " + remote.getMessage());
        }
        return remote;
    }
}
