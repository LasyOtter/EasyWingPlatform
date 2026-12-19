package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.Transaction;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.mapper.TransactionMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存分析 控制器（Task 65 库龄 / 66 呆滞 / 67 报表）
 * <p>
 * 基于 MTR_Inventory（入库时间 CreateDate）与 MTR_Transaction 统计。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "库存分析")
public class AnalyticsController {

    private final InventoryMapper inventoryMapper;
    private final TransactionMapper transactionMapper;

    public AnalyticsController(InventoryMapper inventoryMapper, TransactionMapper transactionMapper) {
        this.inventoryMapper = inventoryMapper;
        this.transactionMapper = transactionMapper;
    }

    /** 库龄区间桶 */
    private static final int[] AGE_BOUNDS = {30, 60, 90, 180};

    @GetMapping("/inventory-age")
    @Operation(summary = "库龄分析（按入库时间距今分组：0-30/31-60/61-90/91-180/180+）")
    public Result<List<AgeBucket>> inventoryAge() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, AgeBucket> buckets = new java.util.LinkedHashMap<>();
        buckets.put("0-30天", new AgeBucket("0-30天", 0, 0));
        buckets.put("31-60天", new AgeBucket("31-60天", 0, 0));
        buckets.put("61-90天", new AgeBucket("61-90天", 0, 0));
        buckets.put("91-180天", new AgeBucket("91-180天", 0, 0));
        buckets.put("180天以上", new AgeBucket("180天以上", 0, 0));
        for (Inventory inv : inventoryMapper.selectList(null)) {
            if (inv.getCreateDate() == null || inv.getQuantity() == null) {
                continue;
            }
            long age = java.time.Duration.between(inv.getCreateDate(), now).toDays();
            String key = age <= AGE_BOUNDS[0]
                    ? "0-30天"
                    : age <= AGE_BOUNDS[1]
                            ? "31-60天"
                            : age <= AGE_BOUNDS[2] ? "61-90天" : age <= AGE_BOUNDS[3] ? "91-180天" : "180天以上";
            AgeBucket b = buckets.get(key);
            buckets.put(key, new AgeBucket(key, b.totalQty() + inv.getQuantity(), b.skuCount() + 1));
        }
        return Result.ok(List.copyOf(buckets.values()));
    }

    @GetMapping("/slow-moving")
    @Operation(summary = "呆滞库存（默认超过180天无入库）")
    public Result<List<Inventory>> slowMoving(@RequestParam(defaultValue = "180") int days) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(days);
        return Result.ok(inventoryMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                        .lt(Inventory::getCreateDate, threshold)));
    }

    @GetMapping("/inventory/reports")
    @Operation(summary = "库存报表：type=summary 收发存汇总 / 默认流水明细")
    public Result<?> reports(@RequestParam(defaultValue = "detail") String type) {
        if ("summary".equals(type)) {
            Map<String, Double> summary = transactionMapper.selectList(null).stream()
                    .collect(Collectors.groupingBy(
                            Transaction::getTransactionType,
                            Collectors.summingDouble(t -> t.getTransactionQty() == null ? 0 : t.getTransactionQty())));
            return Result.ok(summary);
        }
        return Result.ok(transactionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Transaction>()
                        .orderByDesc(Transaction::getCreateDate)));
    }

    @GetMapping("/inventory/overview")
    @Operation(summary = "库存分析总览（Task 93：总量/可用/SKU/冻结）")
    public Result<Map<String, Object>> inventoryOverview() {
        List<Inventory> all = inventoryMapper.selectList(null);
        double totalQty = all.stream()
                .mapToDouble(i -> i.getQuantity() == null ? 0 : i.getQuantity())
                .sum();
        double frozenQty = all.stream()
                .mapToDouble(i -> i.getAtt1() == null ? 0 : i.getAtt1())
                .sum();
        return Result.ok(Map.of(
                "totalQty",
                totalQty,
                "availableQty",
                totalQty - frozenQty,
                "frozenQty",
                frozenQty,
                "skuCount",
                all.size(),
                "generatedAt",
                LocalDateTime.now()));
    }

    @GetMapping("/inventory/aging")
    @Operation(summary = "库存库龄分析（Task 93 别名，复用库龄分桶）")
    public Result<List<AgeBucket>> inventoryAging() {
        return inventoryAge();
    }

    @GetMapping("/inventory/idle")
    @Operation(summary = "呆滞库存（Task 93 别名，默认超过180天）")
    public Result<List<Inventory>> inventoryIdle(@RequestParam(defaultValue = "180") int days) {
        return slowMoving(days);
    }

    /** 库龄区间统计 */
    record AgeBucket(String bucket, double totalQty, int skuCount) {}
}
