package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.service.SampleOrderService;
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
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public SampleOrderController(SampleOrderService service,
                                 org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this.service = service;
        this.jdbc = jdbc;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<SampleOrder>> list(PageQuery query,
                                                @org.springframework.web.bind.annotation.RequestParam(required = false) String dsId) {
        LambdaQueryWrapper<SampleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(org.springframework.util.StringUtils.hasText(dsId), SampleOrder::getDsId, dsId);
        wrapper.orderByDesc(SampleOrder::getCreateDate);
        Page<SampleOrder> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/put-out")
    @Operation(summary = "样衣外发列表（工单+设计+颜色+开发工厂回填，原 SamplePutOut._Data）")
    public Result<PageResult<java.util.Map<String, Object>>> putOut(
            PageQuery query,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String designCode) {
        StringBuilder sql = new StringBuilder("""
                SELECT so.Id AS id, so.OrderNum AS orderNum, so.DsId AS dsId,
                       ds.DesignCode AS designCode, ds.DesignYear AS designYear, ds.DesignSeason AS designSeason,
                       ds.StyleType3 AS styleType3, ds.SecOperCategory AS secOperCategory,
                       ds.DesignDate AS designDate, ds.IsEnabled AS isEnabled,
                       so.ColorId AS colorId, c.Name AS colorName, c.Code AS colorCode,
                       so.Status AS status, so.Category AS category, so.SampleTime AS sampleTime,
                       so.SampleNum AS sampleNum, so.Reason AS reason, so.IsMtrReady AS isMtrReady,
                       so.DevelopType AS developType, so.DevelopVdId AS developVdId,
                       vd.VdShortName AS developVdShortName, so.CompleteDate AS completeDate,
                       so.SampleRemark AS sampleRemark, so.DoSampleRemark AS doSampleRemark,
                       org.OrganizationName AS organizationName,
                       so.CreateBy AS createBy, so.CreateDate AS createDate
                  FROM DS_SampleOrder so
                  LEFT JOIN DS_Design ds ON ds.Id = so.DsId
                  LEFT JOIN BASE_Color c ON c.Id = so.ColorId
                  LEFT JOIN VD_Vendor vd ON vd.Id = so.DevelopVdId
                  LEFT JOIN SYS_Organization org ON org.OrganizationId = ds.OrganizationId
                 WHERE 1 = 1
                """);
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (org.springframework.util.StringUtils.hasText(designCode)) {
            sql.append(" AND ds.DesignCode LIKE ?");
            args.add("%" + designCode.trim() + "%");
        }
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM (" + sql + ") t", Long.class, args.toArray());
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        java.util.List<Object> pageArgs = new java.util.ArrayList<>(args);
        pageArgs.add(pageSize);
        pageArgs.add((pageNum - 1) * pageSize);
        java.util.List<java.util.Map<String, Object>> rows = jdbc.queryForList(
                sql + " ORDER BY so.CreateDate DESC LIMIT ? OFFSET ?", pageArgs.toArray());
        return Result.ok(PageResult.of(rows, total == null ? 0L : total));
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
