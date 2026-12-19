package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.mapper.DesignLookupMapper;
import com.easywing.platform.scm.design.service.SampleOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * SampleOrder 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/sample-orders")
@Tag(name = "SampleOrder")
public class SampleOrderController {

    private final SampleOrderService service;
    private final DesignLookupMapper lookupMapper;

    public SampleOrderController(SampleOrderService service, DesignLookupMapper lookupMapper) {
        this.service = service;
        this.lookupMapper = lookupMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<SampleOrder>> list(PageQuery query, @RequestParam(required = false) String dsId) {
        LambdaQueryWrapper<SampleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(dsId), SampleOrder::getDsId, dsId);
        wrapper.orderByDesc(SampleOrder::getCreateDate);
        Page<SampleOrder> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/put-out")
    @Operation(summary = "样衣外发列表（工单+设计+颜色+开发工厂回填，原 SamplePutOut._Data）")
    public Result<PageResult<Map<String, Object>>> putOut(
            PageQuery query, @RequestParam(required = false) String designCode) {
        String pattern = StringUtils.hasText(designCode) ? "%" + designCode.trim() + "%" : null;
        long total = lookupMapper.countPutOutOrders(pattern);
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> rows = lookupMapper.selectPutOutOrders(pattern, pageSize, offset);
        return Result.ok(PageResult.of(rows, total));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<SampleOrder> detail(@PathVariable String id) {
        SampleOrder entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "SampleOrder不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<SampleOrder> create(@RequestBody SampleOrder entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<SampleOrder> update(@PathVariable String id, @RequestBody SampleOrder entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "SampleOrder不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "SampleOrder不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
