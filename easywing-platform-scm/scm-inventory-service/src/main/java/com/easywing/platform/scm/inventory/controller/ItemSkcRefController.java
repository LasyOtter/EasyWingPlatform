package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.MtrChangeHeader;
import com.easywing.platform.scm.inventory.service.MtrChangeHeaderService;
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
 * 汇总库存域引用某商品 SKC 的记录数。
 * 说明：`MTR_Inventory.MtrCodeId` 指向物料编码（MTR_MaterielCode），并非商品 SKC，
 * 故不纳入本统计；当前有效引用为物料变更单 `MTR_MtrChangeHeader.ItemSkcId`。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-skc-refs")
@Tag(name = "商品引用校验")
public class ItemSkcRefController {

    private final MtrChangeHeaderService mtrChangeHeaderService;

    public ItemSkcRefController(MtrChangeHeaderService mtrChangeHeaderService) {
        this.mtrChangeHeaderService = mtrChangeHeaderService;
    }

    @GetMapping("/count")
    @Operation(summary = "统计库存域引用数（物料变更单）")
    public Result<Map<String, Object>> count(@RequestParam String itemSkcId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("itemSkcId", itemSkcId);
        if (!StringUtils.hasText(itemSkcId)) {
            out.put("count", 0);
            return Result.ok(out);
        }
        long changes = mtrChangeHeaderService.count(
                new LambdaQueryWrapper<MtrChangeHeader>().eq(MtrChangeHeader::getItemSkcId, itemSkcId));
        out.put("mtrChangeHeaders", changes);
        out.put("count", changes);
        return Result.ok(out);
    }
}
