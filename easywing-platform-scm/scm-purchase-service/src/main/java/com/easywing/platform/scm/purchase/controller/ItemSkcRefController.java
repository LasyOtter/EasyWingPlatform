package com.easywing.platform.scm.purchase.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.entity.ItemMaterielLine;
import com.easywing.platform.scm.purchase.entity.ProductLine;
import com.easywing.platform.scm.purchase.service.ItemMaterielLineService;
import com.easywing.platform.scm.purchase.service.ProductLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 商品引用校验 控制器（item 服务删除前反查）
 * <p>
 * 汇总采购域引用某商品 SKC 的明细条数，供 item 服务删除保护使用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-skc-refs")
@Tag(name = "商品引用校验")
public class ItemSkcRefController {

    private final ItemMaterielLineService itemMaterielLineService;
    private final ProductLineService productLineService;

    public ItemSkcRefController(ItemMaterielLineService itemMaterielLineService,
                                ProductLineService productLineService) {
        this.itemMaterielLineService = itemMaterielLineService;
        this.productLineService = productLineService;
    }

    @GetMapping("/count")
    @Operation(summary = "统计采购域引用数（物料采购明细 + 成品采购明细）")
    public Result<Map<String, Object>> count(@RequestParam String itemSkcId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("itemSkcId", itemSkcId);
        if (!StringUtils.hasText(itemSkcId)) {
            out.put("count", 0);
            return Result.ok(out);
        }
        long matLines = itemMaterielLineService.count(
                new LambdaQueryWrapper<ItemMaterielLine>().eq(ItemMaterielLine::getItemSkcId, itemSkcId));
        long productLines = productLineService.count(
                new LambdaQueryWrapper<ProductLine>().eq(ProductLine::getItemSkcId, itemSkcId));
        out.put("itemMaterielLines", matLines);
        out.put("productLines", productLines);
        out.put("count", matLines + productLines);
        return Result.ok(out);
    }
}
