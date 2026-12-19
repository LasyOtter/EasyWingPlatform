package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.AutoProductDefPoQty;
import com.easywing.platform.scm.purchase.service.AutoProductDefPoQtyService;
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
 * AutoProductDefPoQty 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/auto-product-def-po-qties")
@Tag(name = "AutoProductDefPoQty")
public class AutoProductDefPoQtyController {

    private final AutoProductDefPoQtyService service;

    public AutoProductDefPoQtyController(AutoProductDefPoQtyService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<AutoProductDefPoQty>> list(PageQuery query) {
        LambdaQueryWrapper<AutoProductDefPoQty> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AutoProductDefPoQty::getId);
        Page<AutoProductDefPoQty> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<AutoProductDefPoQty> detail(@PathVariable String id) {
        AutoProductDefPoQty entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "AutoProductDefPoQty不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<AutoProductDefPoQty> create(@RequestBody AutoProductDefPoQty entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<AutoProductDefPoQty> update(@PathVariable String id, @RequestBody AutoProductDefPoQty entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "AutoProductDefPoQty不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "AutoProductDefPoQty不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
