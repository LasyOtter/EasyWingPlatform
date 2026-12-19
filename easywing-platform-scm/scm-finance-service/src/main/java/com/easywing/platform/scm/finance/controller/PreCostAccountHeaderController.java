package com.easywing.platform.scm.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.finance.entity.PreCostAccountHeader;
import com.easywing.platform.scm.finance.service.PreCostAccountHeaderService;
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
 * PreCostAccountHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/pre-cost-account-headers")
@Tag(name = "PreCostAccountHeader")
public class PreCostAccountHeaderController {

    private final PreCostAccountHeaderService service;

    public PreCostAccountHeaderController(PreCostAccountHeaderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<PreCostAccountHeader>> list(PageQuery query) {
        LambdaQueryWrapper<PreCostAccountHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PreCostAccountHeader::getCreateDate);
        Page<PreCostAccountHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<PreCostAccountHeader> detail(@PathVariable String id) {
        PreCostAccountHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "PreCostAccountHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<PreCostAccountHeader> create(@RequestBody PreCostAccountHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<PreCostAccountHeader> update(@PathVariable String id, @RequestBody PreCostAccountHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "PreCostAccountHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "PreCostAccountHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
