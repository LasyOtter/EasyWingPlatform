package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.DesignMfgSizeHeader;
import com.easywing.platform.scm.design.service.DesignMfgSizeHeaderService;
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
 * DesignMfgSizeHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/design-mfg-size-headers")
@Tag(name = "DesignMfgSizeHeader")
public class DesignMfgSizeHeaderController {

    private final DesignMfgSizeHeaderService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public DesignMfgSizeHeaderController(DesignMfgSizeHeaderService service,
                                         org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<DesignMfgSizeHeader>> list(PageQuery query,
                                                        @org.springframework.web.bind.annotation.RequestParam(required = false) String dsId) {
        LambdaQueryWrapper<DesignMfgSizeHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(org.springframework.util.StringUtils.hasText(dsId), DesignMfgSizeHeader::getDsId, dsId);
        wrapper.orderByDesc(DesignMfgSizeHeader::getCreateDate);
        Page<DesignMfgSizeHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<DesignMfgSizeHeader> detail(@PathVariable String id) {
        DesignMfgSizeHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "DesignMfgSizeHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<DesignMfgSizeHeader> create(@RequestBody DesignMfgSizeHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<DesignMfgSizeHeader> update(@PathVariable String id, @RequestBody DesignMfgSizeHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "DesignMfgSizeHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（级联删除尺寸明细）")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "DesignMfgSizeHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "尺寸明细")
    public Result<java.util.List<java.util.Map<String, Object>>> lines(@PathVariable String id) {
        return Result.ok(jdbcTemplate.queryForList("""
                SELECT LineId AS lineId, MeasurePart AS measurePart, MeasureMethod AS measureMethod,
                       XS_Value AS xsValue, S_Value AS sValue, M_Value AS mValue, L_Value AS lValue,
                       XL_Value AS xlValue, XXL_Value AS xxlValue, XXXL_Value AS xxxlValue,
                       XXXXL_Value AS xxxxlValue, XXXXXL_Value AS xxxxxlValue,
                       F_Value AS fValue, ErrorValue AS errorValue,
                       StepValue AS stepValue, StepValue2 AS stepValue2,
                       RankNo AS rankNo, Remark AS remark, CreateFrom AS createFrom
                FROM DS_DesignMfgSizeLine WHERE HeadId = ? ORDER BY RankNo
                """, id));
    }

    /**
     * 按品类尺寸模板复制尺寸明细（原 `DS/DesignMfg/_Add` 的核心行为）。
     * <p>原系统新增款号工艺尺寸时，会用品类标准里的模板行填充本款号的测量部位。
     */
    @PostMapping("/{id}/copy-from-template")
    @Operation(summary = "按品类尺寸模板复制尺寸明细（覆盖式）")
    public Result<java.util.Map<String, Object>> copyFromTemplate(
            @PathVariable String id, @RequestBody CopyTemplateRequest request) {
        int copied = service.copyFromTemplate(id, request.tplHeadId());
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("headId", id);
        out.put("copiedLines", copied);
        return Result.ok(out);
    }

    /** 复制模板请求体 */
    record CopyTemplateRequest(String tplHeadId) {}
}
