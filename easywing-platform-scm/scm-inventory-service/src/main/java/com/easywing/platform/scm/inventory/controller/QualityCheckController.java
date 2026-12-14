package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.QualityCheck;
import com.easywing.platform.scm.inventory.service.QualityCheckService;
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
 * QualityCheck 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/quality-checks")
@Tag(name = "QualityCheck")
public class QualityCheckController {

    private final QualityCheckService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public QualityCheckController(QualityCheckService service,
                                  org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<QualityCheck>> list(PageQuery query) {
        LambdaQueryWrapper<QualityCheck> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(QualityCheck::getCreateDate);
        Page<QualityCheck> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<QualityCheck> detail(@PathVariable String id) {
        QualityCheck entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "QualityCheck不存在: " + id);
        }
        return Result.ok(entity);
    }

    /**
     * 物料质检报告打印数据（原 {@code Print_QTReport}）。
     * <p>抬头为质检单本身；明细含每项检查的项目/方法/标准/结果值/判定，并按 RankNo 排序。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "物料质检报告打印数据（抬头+检查明细）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        QualityCheck head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "质检单不存在: " + id);
        }
        java.util.List<java.util.Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT i.CheckItem AS checkItem, i.CheckMethod AS checkMethod,
                       i.CheckStandard AS checkStandard, i.CheckCategory AS checkCategory,
                       i.RankNo AS rankNo,
                       r.CheckVaule AS checkValue, r.CheckResult AS checkResult,
                       r.Remark AS remark, r.CreateBy AS createBy, r.CreateDate AS createDate
                  FROM MTR_QualityCheckItemResult r
                  LEFT JOIN MTR_QualityCheckItem i ON i.Id = r.QualityCheckItemId
                 WHERE r.QualityCheckId = ?
                 ORDER BY i.RankNo, r.CreateDate
                """, id);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("rows", rows);
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<QualityCheck> create(@RequestBody QualityCheck entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<QualityCheck> update(@PathVariable String id, @RequestBody QualityCheck entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "QualityCheck不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "QualityCheck不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
