package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.service.PdaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * PDA 移动作业 控制器（Task 70）
 * <p>
 * 扫码入库/出库/盘点：任务列表由库存聚合推导，扫码校验物料与仓库匹配，
 * 提交落到 MTR_Inventory / MTR_Transaction（盘点落 MTR_QtyCheck*）。
 * 离线缓存与断网重传由 PDA 客户端负责，服务端提供幂等友好的提交接口。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/inventory/pda")
@Tag(name = "PDA移动作业")
public class PdaController {

    private final PdaService pdaService;

    public PdaController(PdaService pdaService) {
        this.pdaService = pdaService;
    }

    @GetMapping("/tasks")
    @Operation(summary = "作业任务列表（在库物料待作业 + 今日已提交）")
    public Result<Map<String, Object>> tasks(
            @RequestParam(required = false) String warehouseId, @RequestParam(required = false) Integer limit) {
        return Result.ok(pdaService.tasks(warehouseId, limit));
    }

    @PostMapping("/scan")
    @Operation(summary = "扫码识别（校验物料启用/颜色/仓库匹配，带出库存）")
    public Result<Map<String, Object>> scan(@RequestBody ScanRequest request) {
        return Result.ok(pdaService.scan(request.code(), request.warehouseId(), request.colorId(), request.sizeId()));
    }

    @PostMapping("/submit")
    @Operation(summary = "提交作业（入库/出库/盘点落库）")
    public Result<Map<String, Object>> submit(@RequestBody SubmitRequest request) {
        return Result.ok(pdaService.submit(
                request.type(),
                request.mtrCodeId(),
                request.qty(),
                request.warehouseLocationId(),
                request.lotNumber(),
                request.orderNum(),
                request.user()));
    }

    /**
     * 幂等提交（断网重传）。
     * <p>PDA 离线队列重传时 {@code requestId} 必须保持一致：同一请求号只落库一次，
     * 重复提交原样返回首次结果并标记 {@code duplicated=true}。
     */
    @PostMapping("/submit-once")
    @Operation(summary = "幂等提交（同一 requestId 只落库一次，用于断网重传）")
    public Result<Map<String, Object>> submitOnce(@RequestBody SubmitOnceRequest request) {
        return Result.ok(pdaService.submitOnce(
                request.requestId(),
                request.type(),
                request.mtrCodeId(),
                request.qty(),
                request.warehouseLocationId(),
                request.lotNumber(),
                request.orderNum(),
                request.user()));
    }

    /** 批量提交（离线队列一次性重传），单条失败不影响其余 */
    @PostMapping("/submit-batch")
    @Operation(summary = "批量提交离线队列（逐条幂等）")
    public Result<Map<String, Object>> submitBatch(@RequestBody java.util.List<Map<String, Object>> items) {
        return Result.ok(pdaService.submitBatch(items));
    }

    /** 扫码请求体 */
    public record ScanRequest(String code, String warehouseId, String colorId, String sizeId) {}

    /** 提交请求体 */
    public record SubmitRequest(
            String type,
            String mtrCodeId,
            Double qty,
            String warehouseLocationId,
            String lotNumber,
            String orderNum,
            String user) {}

    /** 幂等提交请求体 */
    public record SubmitOnceRequest(
            String requestId,
            String type,
            String mtrCodeId,
            Double qty,
            String warehouseLocationId,
            String lotNumber,
            String orderNum,
            String user) {}
}
