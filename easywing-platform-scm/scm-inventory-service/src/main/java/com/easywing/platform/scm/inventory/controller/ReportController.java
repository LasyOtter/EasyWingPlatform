package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 库存报表 控制器（Task 67）
 * <p>
 * 收发存汇总（期初/入库/出库/期末，勾稽校验）、流水明细、多维度统计与 CSV 导出。
 * 期间必填；跨期支持按天/月汇总；导出为 UTF-8 BOM CSV（Excel 直接打开）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/inventory/reports")
@Tag(name = "库存报表")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @Operation(summary = "收发存汇总（groupBy=none/mtr/warehouse/day/month）")
    public Result<Map<String, Object>> summary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String mtrCodeId,
            @RequestParam(defaultValue = "mtr") String groupBy) {
        return Result.ok(reportService.summary(start, end, warehouseId, mtrCodeId, groupBy));
    }

    @GetMapping("/detail")
    @Operation(summary = "库存交易流水明细（分页）")
    public Result<Map<String, Object>> detail(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String mtrCodeId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size) {
        return Result.ok(reportService.detail(start, end, warehouseId, mtrCodeId, page, size));
    }

    @GetMapping("/dimension")
    @Operation(summary = "多维度统计（dimension=mtr/warehouse/day/month）")
    public Result<List<Map<String, Object>>> dimension(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(defaultValue = "mtr") String dimension,
            @RequestParam(required = false) String warehouseId) {
        return Result.ok(reportService.dimension(start, end, dimension, warehouseId));
    }

    @GetMapping("/export")
    @Operation(summary = "导出 CSV（reportType=summary/detail/dimension）")
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "summary") String reportType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String mtrCodeId,
            @RequestParam(defaultValue = "mtr") String groupBy) {
        String csv = reportService.exportCsv(reportType, start, end, warehouseId, mtrCodeId, groupBy);
        String fileName = "inventory-report-" + reportType + "-" + start + "_" + end + ".csv";
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }
}
