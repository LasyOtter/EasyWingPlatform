package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.Config;
import com.easywing.platform.scm.system.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统配置 控制器（Task 97）
 * <p>
 * 配置键唯一、值类型校验（paraType 1=数值 2=布尔 3=字符串 4=枚举）、启用/停用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/system/config")
@Tag(name = "系统配置")
public class ConfigController {

    private final ConfigService service;

    public ConfigController(ConfigService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "配置列表（按配置键/说明搜索）")
    public Result<PageResult<Config>> list(PageQuery query) {
        LambdaQueryWrapper<Config> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Config::getParaCode, query.getKeyword())
                    .or().like(Config::getParaDesc, query.getKeyword()));
        }
        wrapper.orderByAsc(Config::getRankNo).orderByAsc(Config::getId);
        Page<Config> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Config> detail(@PathVariable Integer id) {
        Config entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "配置项不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增配置项")
    public Result<Config> create(@RequestBody Config entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新配置值")
    @PreAuthorize("@authz.allow('system:config:update')")
    public Result<Config> update(@PathVariable Integer id, @RequestBody Config entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "配置项不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "启用配置项")
    public Result<Void> enable(@PathVariable Integer id) {
        service.setEnabled(id, true);
        return Result.ok();
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "停用配置项")
    public Result<Void> disable(@PathVariable Integer id) {
        service.setEnabled(id, false);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置项")
    public Result<Void> delete(@PathVariable Integer id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "配置项不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
