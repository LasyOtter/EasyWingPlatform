package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.ItemProcTplHeader;
import com.easywing.platform.scm.design.service.ItemProcTplHeaderService;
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
 * ItemProcTplHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-proc-tpl-headers")
@Tag(name = "ItemProcTplHeader")
public class ItemProcTplHeaderController {

    private final ItemProcTplHeaderService service;

    public ItemProcTplHeaderController(ItemProcTplHeaderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ItemProcTplHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ItemProcTplHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ItemProcTplHeader::getCreateDate);
        Page<ItemProcTplHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "模板明细（按排序值升序，原 ItemProcTplLine_Data）")
    public Result<java.util.List<com.easywing.platform.scm.design.entity.ItemProcTplLine>> lines(
            @PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        return Result.ok(
                ((com.easywing.platform.scm.design.service.impl.ItemProcTplHeaderServiceImpl) service).lines(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ItemProcTplHeader> detail(@PathVariable String id) {
        ItemProcTplHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemProcTplHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ItemProcTplHeader> create(@RequestBody ItemProcTplHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ItemProcTplHeader> update(@PathVariable String id, @RequestBody ItemProcTplHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemProcTplHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemProcTplHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
