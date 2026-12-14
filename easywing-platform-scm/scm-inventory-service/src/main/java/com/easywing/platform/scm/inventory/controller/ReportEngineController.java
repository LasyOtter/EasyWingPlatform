package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.service.ReportEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 通用报表引擎 控制器
 * <p>
 * 把原系统 40 个 RPT 控制器的「一页一 SQL 硬编码」改为配置驱动：
 * 报表定义存于 {@code Rpt_Definition}，本控制器统一提供
 * 列表 / 详情 / 查询 / 导出 四个能力，前端一套组件可渲染全部报表。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/report-engine")
@Tag(name = "通用报表引擎")
public class ReportEngineController {

    private final ReportEngineService engine;

    public ReportEngineController(ReportEngineService engine) {
        this.engine = engine;
    }

    @GetMapping("/definitions")
    @Operation(summary = "报表清单（按域筛选）")
    public Result<List<Map<String, Object>>> definitions(@RequestParam(required = false) String domainCode) {
        return Result.ok(engine.listDefinitions(domainCode));
    }

    @GetMapping("/definitions/{defCode}")
    @Operation(summary = "报表定义详情（参数与列配置）")
    public Result<Map<String, Object>> definition(@PathVariable String defCode) {
        return Result.ok(engine.getDefinition(defCode));
    }

    @GetMapping("/{defCode}/data")
    @Operation(summary = "执行报表查询（分页）")
    public Result<Map<String, Object>> data(@PathVariable String defCode,
                                            @RequestParam Map<String, Object> params,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int size,
                                            @RequestParam(required = false) String sortField,
                                            @RequestParam(required = false) String sortOrder) {
        // 分页/排序参数从业务条件中剔除，避免被当作 SQL 参数
        params.remove("page");
        params.remove("size");
        params.remove("sortField");
        params.remove("sortOrder");
        return Result.ok(engine.query(defCode, params, page, size, sortField, sortOrder));
    }

    @GetMapping("/{defCode}/export")
    @Operation(summary = "导出报表 CSV（UTF-8 BOM）")
    public ResponseEntity<byte[]> export(@PathVariable String defCode,
                                         @RequestParam Map<String, Object> params,
                                         @RequestParam(defaultValue = "50000") int maxRows) {
        params.remove("maxRows");
        byte[] body = engine.exportCsv(defCode, params, maxRows);
        String filename = URLEncoder.encode(defCode + ".csv", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + filename)
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }

    @GetMapping("/{defCode}/export-excel")
    @Operation(summary = "导出报表 Excel（.xlsx）")
    public ResponseEntity<byte[]> exportExcel(@PathVariable String defCode,
                                              @RequestParam Map<String, Object> params,
                                              @RequestParam(defaultValue = "50000") int maxRows) {
        params.remove("maxRows");
        byte[] body = engine.exportExcel(defCode, params, maxRows);
        String filename = URLEncoder.encode(defCode + ".xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(body);
    }
}
