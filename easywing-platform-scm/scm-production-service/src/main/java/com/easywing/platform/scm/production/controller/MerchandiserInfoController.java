package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.MerchandiserInfo;
import com.easywing.platform.scm.production.service.MerchandiserInfoService;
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
 * MerchandiserInfo 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/merchandiser-infos")
@Tag(name = "MerchandiserInfo")
public class MerchandiserInfoController {

    private final MerchandiserInfoService service;

    public MerchandiserInfoController(MerchandiserInfoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<MerchandiserInfo>> list(PageQuery query) {
        LambdaQueryWrapper<MerchandiserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(MerchandiserInfo::getCreateDate);
        Page<MerchandiserInfo> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<MerchandiserInfo> detail(@PathVariable String id) {
        MerchandiserInfo entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "MerchandiserInfo不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<MerchandiserInfo> create(@RequestBody MerchandiserInfo entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<MerchandiserInfo> update(@PathVariable String id, @RequestBody MerchandiserInfo entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "MerchandiserInfo不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "MerchandiserInfo不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    /**
     * 修改跟单员（原 {@code PDC/Merchandiser/setMerchandiser}）。
     */
    @PostMapping("/set-merchandiser")
    @Operation(summary = "修改跟单员（按采购行定位生产订单分配）")
    public Result<java.util.Map<String, Object>> setMerchandiser(@RequestBody SetMerchandiserRequest req) {
        String m = service.setMerchandiser(req.poProductLineId(), req.merchandiser());
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("poProductLineId", req.poProductLineId());
        out.put("merchandiser", m);
        return Result.ok(out);
    }

    /** 跟单员设置请求体 */
    record SetMerchandiserRequest(String poProductLineId, String merchandiser) {}
}
