package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.service.InventoryService;
import com.easywing.platform.scm.inventory.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存 控制器（Task 58/60/64）
 * <p>
 * 列表支持按物料/仓库/库位/批次筛选与批次汇总(byLot)；冻结/解冻；流水穿透。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/inventory/stocks")
@Tag(name = "库存管理")
public class InventoryController {

    private final InventoryService service;
    private final TransactionService transactionService;

    public InventoryController(InventoryService service, TransactionService transactionService) {
        this.service = service;
        this.transactionService = transactionService;
    }

    @GetMapping
    @Operation(summary = "列表（分页，按物料/仓库库位/批次筛选，byLot=true 按批次汇总）")
    public Result<PageResult<Inventory>> list(
            PageQuery query,
            @RequestParam(required = false) String mtrCodeId,
            @RequestParam(required = false) String warehouseLocationId,
            @RequestParam(required = false) String lotNumber,
            @RequestParam(required = false, defaultValue = "false") boolean byLot) {
        if (byLot) {
            List<Inventory> all = service.lambdaQuery()
                    .eq(mtrCodeId != null, Inventory::getMtrCodeId, mtrCodeId)
                    .eq(warehouseLocationId != null, Inventory::getWarehouseLocationId, warehouseLocationId)
                    .isNotNull(Inventory::getLotNumber)
                    .list();
            Map<String, List<Inventory>> grouped = all.stream().collect(Collectors.groupingBy(Inventory::getLotNumber));
            List<Inventory> aggregated = grouped.entrySet().stream()
                    .map(entry -> {
                        Inventory agg = new Inventory();
                        agg.setLotNumber(entry.getKey());
                        agg.setQuantity(entry.getValue().stream()
                                .mapToDouble(i -> i.getQuantity() == null ? 0 : i.getQuantity())
                                .sum());
                        return agg;
                    })
                    .collect(Collectors.toList());
            return Result.ok(PageResult.of(aggregated, aggregated.size()));
        }
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(mtrCodeId != null, Inventory::getMtrCodeId, mtrCodeId)
                .eq(warehouseLocationId != null, Inventory::getWarehouseLocationId, warehouseLocationId)
                .eq(lotNumber != null, Inventory::getLotNumber, lotNumber)
                .orderByDesc(Inventory::getCreateDate);
        Page<Inventory> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Inventory> detail(@PathVariable String id) {
        Inventory entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/transactions")
    @Operation(summary = "库存流水穿透（按关联单据）")
    public Result<List<Transaction>> transactions(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存不存在: " + id);
        }
        return Result.ok(transactionService
                .lambdaQuery()
                .eq(Transaction::getSourceHeadId, id)
                .orderByDesc(Transaction::getCreateDate)
                .list());
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<Inventory> create(@RequestBody Inventory entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<Inventory> update(@PathVariable String id, @RequestBody Inventory entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/freeze")
    @Operation(summary = "冻结库存（数量>0且≤可用，原因必填）")
    public Result<Void> freeze(@PathVariable String id, @RequestBody FreezeRequest request) {
        service.freeze(id, request.qty(), request.reason());
        return Result.ok();
    }

    @PostMapping("/{id}/unfreeze")
    @Operation(summary = "解冻库存（冻结量归零，理由必填）")
    public Result<Void> unfreeze(@PathVariable String id, @RequestBody UnfreezeRequest request) {
        service.unfreeze(id, request.reason());
        return Result.ok();
    }

    /** 冻结请求体 */
    record FreezeRequest(Double qty, String reason) {}

    /** 解冻请求体 */
    record UnfreezeRequest(String reason) {}
}
