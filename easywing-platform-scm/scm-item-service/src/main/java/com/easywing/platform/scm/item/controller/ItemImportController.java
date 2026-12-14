package com.easywing.platform.scm.item.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.item.dto.ImportResult;
import com.easywing.platform.scm.item.service.ItemImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 商品批量导入 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/items")
@Tag(name = "商品管理", description = "商品批量导入接口")
public class ItemImportController {

    private final ItemImportService itemImportService;

    public ItemImportController(ItemImportService itemImportService) {
        this.itemImportService = itemImportService;
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入商品（Excel .xlsx，≤10MB）")
    public Result<ImportResult> importExcel(@RequestParam("file") MultipartFile file) {
        return Result.ok(itemImportService.importExcel(file));
    }

    @GetMapping("/import-template")
    @Operation(summary = "下载商品导入模板（.xlsx）")
    public ResponseEntity<byte[]> importTemplate() {
        byte[] body = itemImportService.buildTemplate();
        String filename = URLEncoder.encode("商品导入模板.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(body);
    }
}
