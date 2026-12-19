package com.easywing.platform.scm.base.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.Flie;
import com.easywing.platform.scm.base.service.FlieService;
import com.easywing.platform.scm.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件中心 控制器（Task 31）
 * <p>
 * 设计附件集中管理：上传登记（类型/大小校验 + 同名新版本）、
 * 逻辑删除、版本历史与预览/下载地址下发。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "文件中心")
public class FlieController {

    private final FlieService service;

    public FlieController(FlieService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "文件列表（过滤已删，可按业务对象过滤）")
    public Result<List<Flie>> list(
            @RequestParam(required = false) String sourceId, @RequestParam(required = false) String sourceTable) {
        return Result.ok(service.listActive(sourceId, sourceTable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "文件详情")
    public Result<Flie> detail(@PathVariable String id) {
        Flie entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "文件不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "上传登记（类型白名单 + 20MB 上限 + 业务关联必填；同名同源自动新版本）")
    public Result<Flie> upload(@RequestBody Flie entity) {
        return Result.ok(service.upload(entity));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（逻辑删除，前端需二次确认）")
    public Result<Void> delete(@PathVariable String id) {
        service.deleteLogically(id);
        return Result.ok();
    }

    @GetMapping("/{id}/versions")
    @Operation(summary = "版本历史（同名同源全部版本）")
    public Result<List<Flie>> versions(@PathVariable String id) {
        return Result.ok(service.versions(id));
    }

    @GetMapping("/{id}/preview")
    @Operation(summary = "在线预览（图片/PDF 返回预览地址）")
    public Result<Map<String, Object>> preview(@PathVariable String id) {
        Flie entity = requireFile(id);
        return Result.ok(Map.of(
                "fileName", entity.getFileName(),
                "fileType", entity.getFileType() == null ? "" : entity.getFileType(),
                "previewUrl", entity.getFilePath() == null ? "" : entity.getFilePath()));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "下载（返回下载地址）")
    public Result<Map<String, Object>> download(@PathVariable String id) {
        Flie entity = requireFile(id);
        return Result.ok(Map.of(
                "fileName",
                entity.getFileName(),
                "downloadUrl",
                entity.getFilePath() == null ? "" : entity.getFilePath()));
    }

    /** 取文件且校验未删除 */
    private Flie requireFile(String id) {
        Flie entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "文件不存在: " + id);
        }
        if (Boolean.TRUE.equals(entity.getIsDeleted())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "文件已删除: " + id);
        }
        return entity;
    }
}
