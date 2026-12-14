package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.TakeMtrOutHeader;
import com.easywing.platform.scm.inventory.service.TakeMtrOutHeaderService;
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
 * TakeMtrOutHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/take-mtr-out-headers")
@Tag(name = "TakeMtrOutHeader")
public class TakeMtrOutHeaderController {

    private final TakeMtrOutHeaderService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public TakeMtrOutHeaderController(TakeMtrOutHeaderService service,
                                      org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 物料出库单打印数据（原 {@code TakeMtrOut_Print}）。
     * <p>抬头：出库单号/领料单号/领料人/SPU/出库日期/加工类别；明细：物料编码/名称/规格/颜色/单位/出库数量。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "物料出库单打印数据（抬头+明细）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        TakeMtrOutHeader head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "出库单不存在: " + id);
        }
        java.util.Map<String, Object> orderInfo = jdbcTemplate.queryForList("""
                SELECT oh.OrderNum AS orderNum, oh.CreateDate AS createDate,
                       th.OrderNum AS takeOrderNum, th.TakeUser AS takeUser,
                       th.ItemSpu AS itemSpu, th.OrderCatagory AS orderCatagory,
                       v.VdShortName AS vdShortName
                  FROM MTR_TakeMtrOutHeader oh
                  LEFT JOIN MTR_TakeMtrHeader th ON th.HeadId = oh.TakeMtrId
                  LEFT JOIN VD_Vendor v ON v.Id = th.VdId
                 WHERE oh.HeadId = ?
                """, id).stream().findFirst().orElse(null);
        java.util.List<java.util.Map<String, Object>> lines = jdbcTemplate.queryForList("""
                SELECT mtr.MtrCode AS itemCode, mtr.MtrName AS itemName,
                       mc.ItemName AS colorName, mtr.MtrUnit AS mtrUnit,
                       mtr.MtrStandard AS mtrStandard, mtr.MtrWidth AS mtrWidth,
                       ol.TakeOutQty AS takeOutQty
                  FROM MTR_TakeMtrOutLine ol
                  LEFT JOIN MTR_MaterielCode mc ON mc.Id = ol.MtrCodeId
                  LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
                 WHERE ol.HeadId = ?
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
    public Result<PageResult<TakeMtrOutHeader>> list(PageQuery query) {
        LambdaQueryWrapper<TakeMtrOutHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TakeMtrOutHeader::getCreateDate);
        Page<TakeMtrOutHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<TakeMtrOutHeader> detail(@PathVariable String id) {
        TakeMtrOutHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "TakeMtrOutHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<TakeMtrOutHeader> create(@RequestBody TakeMtrOutHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<TakeMtrOutHeader> update(@PathVariable String id, @RequestBody TakeMtrOutHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "TakeMtrOutHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "TakeMtrOutHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
