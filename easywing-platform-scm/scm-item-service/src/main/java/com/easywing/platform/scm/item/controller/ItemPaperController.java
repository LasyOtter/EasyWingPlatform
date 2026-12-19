package com.easywing.platform.scm.item.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.item.entity.ItemPaper;
import com.easywing.platform.scm.item.service.ItemPaperService;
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
 * ItemPaper 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-papers")
@Tag(name = "ItemPaper")
public class ItemPaperController {

    private final ItemPaperService service;

    public ItemPaperController(ItemPaperService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ItemPaper>> list(PageQuery query) {
        LambdaQueryWrapper<ItemPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ItemPaper::getCreateDate);
        Page<ItemPaper> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/with-detail")
    @Operation(summary = "图纸列表（关联回填款号/设计/尺码等，原 _Data 口径）")
    public Result<java.util.List<java.util.Map<String, Object>>> withDetail() {
        return Result.ok(((com.easywing.platform.scm.item.service.impl.ItemPaperServiceImpl) service).listWithDetail());
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ItemPaper> detail(@PathVariable String id) {
        ItemPaper entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemPaper不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ItemPaper> create(@RequestBody ItemPaper entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ItemPaper> update(@PathVariable String id, @RequestBody ItemPaper entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemPaper不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemPaper不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
