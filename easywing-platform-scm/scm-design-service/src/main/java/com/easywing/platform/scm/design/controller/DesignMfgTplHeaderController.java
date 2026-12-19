package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.DesignMfgTplHeader;
import com.easywing.platform.scm.design.mapper.DesignLookupMapper;
import com.easywing.platform.scm.design.service.DesignMfgTplHeaderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * DesignMfgTplHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/design-mfg-tpl-headers")
@Tag(name = "DesignMfgTplHeader")
public class DesignMfgTplHeaderController {

    private final DesignMfgTplHeaderService service;
    private final DesignLookupMapper lookupMapper;

    public DesignMfgTplHeaderController(DesignMfgTplHeaderService service, DesignLookupMapper lookupMapper) {
        this.service = service;
        this.lookupMapper = lookupMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<DesignMfgTplHeader>> list(PageQuery query) {
        LambdaQueryWrapper<DesignMfgTplHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DesignMfgTplHeader::getCreateDate);
        Page<DesignMfgTplHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "模板测量部位明细（按排序值升序，工艺尺寸「从模板复制」数据源）")
    public Result<List<Map<String, Object>>> lines(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "尺寸工艺模板不存在: " + id);
        }
        return Result.ok(lookupMapper.selectTplMeasureLines(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<DesignMfgTplHeader> detail(@PathVariable String id) {
        DesignMfgTplHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "DesignMfgTplHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<DesignMfgTplHeader> create(@RequestBody DesignMfgTplHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<DesignMfgTplHeader> update(@PathVariable String id, @RequestBody DesignMfgTplHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "DesignMfgTplHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "DesignMfgTplHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
