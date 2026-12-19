package com.easywing.platform.scm.item.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.item.entity.ItemBarCode;
import com.easywing.platform.scm.item.mapper.ItemLookupMapper;
import com.easywing.platform.scm.item.service.ItemBarCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * ItemBarCode 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-bar-codes")
@Tag(name = "ItemBarCode")
public class ItemBarCodeController {

    private final ItemBarCodeService service;
    private final ItemLookupMapper lookupMapper;

    public ItemBarCodeController(ItemBarCodeService service, ItemLookupMapper lookupMapper) {
        this.service = service;
        this.lookupMapper = lookupMapper;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<ItemBarCode>> list(PageQuery query) {
        LambdaQueryWrapper<ItemBarCode> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ItemBarCode::getCreateDate);
        Page<ItemBarCode> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ItemBarCode> detail(@PathVariable String id) {
        ItemBarCode entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemBarCode不存在: " + id);
        }
        return Result.ok(entity);
    }

    /**
     * 条码标签打印数据（原 {@code /ds/ItemCertificate/index}、{@code Print_Certificate/Print_Certificate2}、
     * {@code Print_WaterMark}）。
     * <p>按款号（ItemSkc）或 SKU 取标签行：商品名/颜色/尺码/条码/吊牌价；
     * 尺码来自 {@code DS_ItemCertificate}，条码来自 {@code DS_ItemBarCode}，两者左连接合并。
     */
    @GetMapping("/print-data")
    @Operation(summary = "条码/水洗唛打印数据（按款号或 SKU）")
    public Result<java.util.Map<String, Object>> printData(
            @RequestParam(required = false) String itemSkc, @RequestParam(required = false) String itemSku) {
        if (!org.springframework.util.StringUtils.hasText(itemSkc)
                && !org.springframework.util.StringUtils.hasText(itemSku)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "款号(itemSkc)与SKU(itemSku)至少填一个");
        }
        String skc = org.springframework.util.StringUtils.hasText(itemSkc) ? itemSkc.trim() : null;
        String sku = org.springframework.util.StringUtils.hasText(itemSku) ? itemSku.trim() : null;
        java.util.List<java.util.Map<String, Object>> rows = lookupMapper.selectBarCodePrintData(skc, sku);
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("rows", rows);
        out.put("total", rows.size());
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<ItemBarCode> create(@RequestBody ItemBarCode entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ItemBarCode> update(@PathVariable String id, @RequestBody ItemBarCode entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemBarCode不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "ItemBarCode不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
