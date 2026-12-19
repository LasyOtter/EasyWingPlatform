package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.BomMtrOutCheck;
import com.easywing.platform.scm.design.service.BomMtrOutCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * BomMtrOutCheck 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/bom-mtr-out-checks")
@Tag(name = "BomMtrOutCheck")
public class BomMtrOutCheckController {

    private final BomMtrOutCheckService service;

    public BomMtrOutCheckController(BomMtrOutCheckService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<BomMtrOutCheck>> list(PageQuery query) {
        LambdaQueryWrapper<BomMtrOutCheck> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(BomMtrOutCheck::getCreateDate);
        Page<BomMtrOutCheck> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<BomMtrOutCheck> detail(@PathVariable String id) {
        BomMtrOutCheck entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BomMtrOutCheck不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<BomMtrOutCheck> create(@RequestBody BomMtrOutCheck entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<BomMtrOutCheck> update(@PathVariable String id, @RequestBody BomMtrOutCheck entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BomMtrOutCheck不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BomMtrOutCheck不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
