package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.StorageQualityHeader;
import com.easywing.platform.scm.purchase.service.StorageQualityHeaderService;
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
 * 入库质检单 控制器（Task 52）
 * <p>
 * 状态机：PENDING(待质检) -> STORED(完成质检入库)。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/quality-inspects")
@Tag(name = "入库质检")
public class StorageQualityHeaderController {

    private final StorageQualityHeaderService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public StorageQualityHeaderController(StorageQualityHeaderService service,
                                          org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 物料入库单打印数据（原 {@code MtrIn_Print}）。
     * <p>抬头：质检单号/采购单号/供应商/创建日期/备注；
     * 明细：物料编码/名称/规格/颜色/门幅/单位/采购数量/到货数量/单价。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "物料入库单打印数据（抬头+明细）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        StorageQualityHeader head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库质检单不存在: " + id);
        }
        java.util.Map<String, Object> orderInfo = jdbcTemplate.queryForList("""
                SELECT psh.CreateDate AS createDate, psh.Remark AS remark,
                       prh.OrderNum AS orderNum, pmh.OrderNum AS poOrderNum,
                       v.VdShortName AS vdShortName
                  FROM PO_StorageQualityHeader psh
                  LEFT JOIN PO_MtrReceiveHeader prh ON prh.HeadId = psh.PoMtrReceiveId
                  LEFT JOIN PO_MaterielHeader pmh ON pmh.HeadId = prh.PoMtrId
                  LEFT JOIN VD_Vendor v ON v.Id = pmh.VdId
                 WHERE psh.HeadId = ?
                """, id).stream().findFirst().orElse(null);
        java.util.List<java.util.Map<String, Object>> lines = jdbcTemplate.queryForList("""
                SELECT mtr.MtrCode AS itemCode, mtr.MtrName AS itemName,
                       mtr.MtrStandard AS mtrStandard, mtr.MtrWidth AS mtrWidth, mtr.MtrUnit AS mtrUnit,
                       mc.ItemName AS colorName,
                       ql.StorageQty AS storageQty, ql.UnitPrice AS unitPrice,
                       w.WarehouseName AS warehouseName
                  FROM PO_StorageQualityLine ql
                  LEFT JOIN MTR_MaterielCode mc ON mc.Id = ql.MtrCodeId
                  LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
                  LEFT JOIN MTR_Warehouse w ON w.Id = ql.WarehouseId
                 WHERE ql.HeadId = ?
                 ORDER BY mtr.MtrCode
                """, id);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("orderInfo", orderInfo);
        out.put("lines", lines);
        return Result.ok(out);
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<StorageQualityHeader>> list(PageQuery query) {
        LambdaQueryWrapper<StorageQualityHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(StorageQualityHeader::getCreateDate);
        Page<StorageQualityHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<StorageQualityHeader> detail(@PathVariable String id) {
        StorageQualityHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库质检单不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<StorageQualityHeader> create(@RequestBody StorageQualityHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<StorageQualityHeader> update(@PathVariable String id, @RequestBody StorageQualityHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库质检单不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "入库质检单不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "完成入库质检：PENDING -> STORED")
    public Result<Void> complete(@PathVariable String id) {
        service.complete(id);
        return Result.ok();
    }
}
