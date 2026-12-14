package com.easywing.platform.scm.item.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.item.entity.ItemBomHeader;
import com.easywing.platform.scm.item.service.ItemBomHeaderService;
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
 * ItemBomHeader 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-bom-headers")
@Tag(name = "ItemBomHeader")
public class ItemBomHeaderController {

    private final ItemBomHeaderService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public ItemBomHeaderController(ItemBomHeaderService service,
                                   org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ItemBomHeader>> list(PageQuery query) {
        LambdaQueryWrapper<ItemBomHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ItemBomHeader::getCreateDate);
        Page<ItemBomHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ItemBomHeader> detail(@PathVariable String id) {
        ItemBomHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemBomHeader不存在: " + id);
        }
        return Result.ok(entity);
    }

    /**
     * 大货BOM打印数据（原 {@code Print_ItemMtrReport}、{@code /rpt/dsitembom/index}）。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "大货BOM打印数据（抬头+明细）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        ItemBomHeader head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "大货BOM不存在: " + id);
        }
        java.util.List<java.util.Map<String, Object>> lines = jdbcTemplate.queryForList("""
                SELECT il.LineId AS lineId, il.MtrCatagory AS mtrCatagory, il.UsePart AS usePart,
                       il.BevUseNum AS bevUseNum, il.ItemUseNum AS itemUseNum, il.NewUseNum AS newUseNum,
                       il.Wastage AS wastage,
                       mtr.MtrCode AS itemCode, mtr.MtrName AS itemName, mtr.MtrUnit AS mtrUnit,
                       mc.ItemName AS colorName, mv.VdColorCode AS vdColorCode,
                       v.VdShortName AS vdShortName,
                       p.ItemPrice AS itemPrice, p.TaxPoint AS taxPoint
                  FROM DS_ItemBomLine il
                  LEFT JOIN MTR_MaterielCode mc ON mc.Id = il.MtrCodeId
                  LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
                  LEFT JOIN MTR_VdMateriel mv ON mv.Id = il.VdMtrId
                  LEFT JOIN VD_Vendor v ON v.Id = mv.VdId
                  LEFT JOIN CST_VdMtrPrice p ON p.VdMtrId = il.VdMtrId
                       AND p.PriceStatus = 1
                       AND DATE(NOW()) BETWEEN DATE(p.StartDate) AND DATE(p.EndDate)
                 WHERE il.HeadId = ?
                 ORDER BY il.MtrCatagory, il.UsePart
                """, id);
        java.util.Map<String, Object> skc = jdbcTemplate.queryForMap("""
                SELECT skc.ItemSkc AS itemSkc, skc.ItemName AS itemName, skc.ItemSpu AS itemSpu,
                       col.Name AS colorNames, skc.SizeGroup AS sizeGroup
                  FROM DS_ItemSkc skc
                  LEFT JOIN BASE_Color col ON col.Id = skc.ColorId
                 WHERE skc.Id = ?
                """, head.getItemSkcId());
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("skc", skc);
        out.put("lines", lines);
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ItemBomHeader> create(@RequestBody ItemBomHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ItemBomHeader> update(@PathVariable String id, @RequestBody ItemBomHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemBomHeader不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemBomHeader不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
