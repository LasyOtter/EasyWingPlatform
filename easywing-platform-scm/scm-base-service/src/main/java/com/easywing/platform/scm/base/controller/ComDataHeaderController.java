package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.ComDataHeader;
import com.easywing.platform.scm.base.service.ComDataHeaderService;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 通用数据字典 控制器（Task 8）
 * <p>
 * 主从结构：字典类型（头）→ 字典明细（行，按 `HeadCode` 关联）。
 * 下方 `/types`、`/types/{code}/items` 为主从维护专用端点；
 * 原有平铺 CRUD 保留以兼容既有调用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/com-data-headers")
@Tag(name = "通用数据字典")
public class ComDataHeaderController {

    private final ComDataHeaderService service;

    public ComDataHeaderController(ComDataHeaderService service) {
        this.service = service;
    }

    // ------------------------------------------------------------------ 主从维护

    @GetMapping("/types")
    @Operation(summary = "字典类型列表（含明细数量）")
    public Result<List<Map<String, Object>>> types() {
        return Result.ok(service.listTypes());
    }

    @PostMapping("/types")
    @Operation(summary = "新建字典类型（编码唯一）")
    public Result<ComDataHeader> createType(@RequestBody ComDataHeader entity) {
        return Result.ok(service.createType(entity));
    }

    @PutMapping("/types/{id}")
    @Operation(summary = "更新字典类型（编码变更同步明细关联）")
    public Result<ComDataHeader> updateType(@PathVariable String id, @RequestBody ComDataHeader entity) {
        return Result.ok(service.updateType(id, entity));
    }

    @DeleteMapping("/types/{id}")
    @Operation(summary = "删除字典类型（存在明细时拒绝）")
    public Result<Void> deleteType(@PathVariable String id) {
        service.deleteType(id);
        return Result.ok();
    }

    @GetMapping("/types/{code}/items")
    @Operation(summary = "字典明细列表")
    public Result<List<ComDataHeader>> items(@PathVariable String code) {
        return Result.ok(service.listItems(code));
    }

    @PostMapping("/types/{code}/items")
    @Operation(summary = "新增/更新字典明细")
    public Result<ComDataHeader> saveItem(@PathVariable String code, @RequestBody ComDataHeader entity) {
        return Result.ok(service.saveItem(code, entity));
    }

    @DeleteMapping("/types/{code}/items/{id}")
    @Operation(summary = "删除字典明细")
    public Result<Void> deleteItem(@PathVariable String code, @PathVariable String id) {
        service.deleteItem(id);
        return Result.ok();
    }

    // ------------------------------------------------------------------ 平铺 CRUD（兼容保留）

    @GetMapping
    @Operation(summary = "列表（分页，平铺）")
    public Result<PageResult<ComDataHeader>> list(PageQuery query,
                                                  @RequestParam(required = false) String headCode) {
        LambdaQueryWrapper<ComDataHeader> wrapper = new LambdaQueryWrapper<>();
        if (headCode != null) {
            wrapper.eq(ComDataHeader::getHeadCode, headCode);
        }
        wrapper.orderByDesc(ComDataHeader::getCreateDate);
        Page<ComDataHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ComDataHeader> detail(@PathVariable String id) {
        ComDataHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ComDataHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增（平铺）")
    public Result<ComDataHeader> create(@RequestBody ComDataHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新（平铺）")
    public Result<ComDataHeader> update(@PathVariable String id, @RequestBody ComDataHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ComDataHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（平铺）")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ComDataHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
