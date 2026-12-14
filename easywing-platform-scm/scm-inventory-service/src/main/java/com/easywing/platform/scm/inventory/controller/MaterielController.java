package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.Materiel;
import com.easywing.platform.scm.inventory.service.MaterielService;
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
 * 物料档案 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/materials")
@Tag(name = "物料档案")
public class MaterielController {

    private final MaterielService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public MaterielController(MaterielService service,
                              org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<Materiel>> list(PageQuery query) {
        LambdaQueryWrapper<Materiel> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Materiel::getCreateDate);
        Page<Materiel> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Materiel> detail(@PathVariable String id) {
        Materiel entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物料档案不存在: " + id);
        }
        return Result.ok(entity);
    }

    /**
     * 物料卡打印数据（原 {@code Print_MtrCard}、{@code Print_MtrInfo}）。
     * <p>抬头取物料档案；明细取该物料下所有供应商物料及其当前有效价格。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "物料卡打印数据（物料档案+供应商物料+有效价）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        Materiel head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物料档案不存在: " + id);
        }
        java.util.List<java.util.Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT mc.ItemName AS colorName, mc.DefaultVdMtrId AS defaultVdMtrId,
                       mv.VdColorCode AS vdColorCode, mv.OrderMinQty AS orderMinQty,
                       mv.DisperseQty AS disperseQty, mv.OrderCycle AS produceCycle,
                       mv.MtrWidth AS mtrWidth, mv.GPerMeter AS gPerMeter,
                       v.VdShortName AS vdShortName, IFNULL(v.VdCodeOld,'') AS vdCode,
                       p.ItemPrice AS itemPrice, p.TaxPoint AS taxPoint,
                       p.StartDate AS startDate, p.EndDate AS endDate
                  FROM MTR_MaterielCode mc
                  JOIN MTR_VdMaterielCross cross1 ON cross1.MtrCodeId = mc.Id
                  JOIN MTR_VdMateriel mv ON mv.Id = cross1.VdMtrId
                  JOIN VD_Vendor v ON v.Id = mv.VdId
                  LEFT JOIN CST_VdMtrPrice p ON p.VdMtrId = mv.Id
                       AND p.PriceStatus = 1
                       AND DATE(NOW()) BETWEEN DATE(p.StartDate) AND DATE(p.EndDate)
                 WHERE mc.MtrId = ?
                 ORDER BY mc.ItemName, v.VdShortName
                """, id);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("rows", rows);
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<Materiel> create(@RequestBody Materiel entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<Materiel> update(@PathVariable String id, @RequestBody Materiel entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物料档案不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物料档案不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
