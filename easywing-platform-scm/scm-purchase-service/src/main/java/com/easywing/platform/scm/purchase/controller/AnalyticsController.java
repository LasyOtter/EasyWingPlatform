package com.easywing.platform.scm.purchase.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import com.easywing.platform.scm.purchase.mapper.ProductHeaderMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 采购/订单分析 控制器（Task 80 采购订单分析 + Task 92 采购分析 + Task 94 订单分析）
 * <p>
 * 基于 PO_ProductHeader 聚合：订单数/下单数量/完工率/准时入库率/供应商排行/品类占比。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "采购分析")
public class AnalyticsController {

    private final ProductHeaderMapper productHeaderMapper;

    public AnalyticsController(ProductHeaderMapper productHeaderMapper) {
        this.productHeaderMapper = productHeaderMapper;
    }

    @GetMapping("/orders")
    @Operation(summary = "采购订单分析总览（Task 80）")
    public Result<Map<String, Object>> orders() {
        return Result.ok(overviewOf(productHeaderMapper.selectList(null)));
    }

    @GetMapping("/orders/overview")
    @Operation(summary = "订单分析-指标（Task 94）")
    public Result<Map<String, Object>> ordersOverview() {
        return Result.ok(overviewOf(productHeaderMapper.selectList(null)));
    }

    @GetMapping("/orders/ontime")
    @Operation(summary = "订单分析-准时/延期清单（Task 94，延期=无准时入库日期）")
    public Result<Map<String, List<ProductHeader>>> ordersOntime() {
        List<ProductHeader> all = productHeaderMapper.selectList(null);
        return Result.ok(Map.of(
                "ontime",
                        all.stream()
                                .filter(p -> p.getStorageOntimeDate() != null)
                                .toList(),
                "delayed",
                        all.stream()
                                .filter(p -> p.getStorageOntimeDate() == null)
                                .toList()));
    }

    @GetMapping("/orders/trend")
    @Operation(summary = "订单趋势（按创建月份聚合）")
    public Result<Map<String, Long>> ordersTrend() {
        return Result.ok(productHeaderMapper.selectList(null).stream()
                .filter(p -> p.getCreateDate() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getCreateDate().getYear() + "-"
                                + String.format("%02d", p.getCreateDate().getMonthValue()),
                        Collectors.counting())));
    }

    @GetMapping("/purchase/overview")
    @Operation(summary = "采购分析总览（Task 92）")
    public Result<Map<String, Object>> purchaseOverview() {
        return Result.ok(overviewOf(productHeaderMapper.selectList(null)));
    }

    @GetMapping("/purchase/supplier")
    @Operation(summary = "供应商采购金额/数量排行")
    public Result<List<Map<String, Object>>> purchaseSupplier() {
        return Result.ok(productHeaderMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(p -> p.getPoVdId() == null ? "未知供应商" : p.getPoVdId()))
                .entrySet()
                .stream()
                .sorted((a, b) -> Double.compare(sumQty(b.getValue()), sumQty(a.getValue())))
                .map(e -> Map.<String, Object>of(
                        "vdId", e.getKey(),
                        "orderCount", e.getValue().size(),
                        "totalQty", sumQty(e.getValue())))
                .toList());
    }

    @GetMapping("/purchase/category")
    @Operation(summary = "品类占比")
    public Result<Map<String, Double>> purchaseCategory() {
        return Result.ok(productHeaderMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(
                        p -> p.getOrderCategory() == null ? "未分类" : p.getOrderCategory(),
                        Collectors.summingDouble(p -> p.getPoQtyTotal() == null ? 0 : p.getPoQtyTotal()))));
    }

    private Map<String, Object> overviewOf(List<ProductHeader> all) {
        double totalQty = sumQty(all);
        long completed = all.stream().filter(p -> p.getCompleteDate() != null).count();
        long ontime = all.stream().filter(p -> p.getStorageOntimeDate() != null).count();
        return Map.of(
                "orderCount",
                all.size(),
                "totalQty",
                totalQty,
                "completeRate",
                all.isEmpty() ? 0 : Math.round(completed * 1000.0 / all.size()) / 10.0,
                "ontimeRate",
                all.isEmpty() ? 0 : Math.round(ontime * 1000.0 / all.size()) / 10.0,
                "generatedAt",
                LocalDateTime.now());
    }

    private double sumQty(List<ProductHeader> list) {
        return list.stream()
                .mapToDouble(p -> p.getPoQtyTotal() == null ? 0 : p.getPoQtyTotal())
                .sum();
    }
}
