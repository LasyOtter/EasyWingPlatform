package com.easywing.platform.scm.production.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.entity.PreparePaperMarker;
import com.easywing.platform.scm.production.entity.PrepareTechData;
import com.easywing.platform.scm.production.service.PreparePaperMarkerService;
import com.easywing.platform.scm.production.service.PrepareTechDataService;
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
 * 汇总生产域引用某商品 SKC 的记录数（排唛图 / 技术资料）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-skc-refs")
@Tag(name = "商品引用校验")
public class ItemSkcRefController {

    private final PreparePaperMarkerService paperMarkerService;
    private final PrepareTechDataService techDataService;

    public ItemSkcRefController(PreparePaperMarkerService paperMarkerService,
                                PrepareTechDataService techDataService) {
        this.paperMarkerService = paperMarkerService;
        this.techDataService = techDataService;
    }

    @GetMapping("/count")
    @Operation(summary = "统计生产域引用数（排唛图 + 技术资料）")
    public Result<Map<String, Object>> count(@RequestParam String itemSkcId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("itemSkcId", itemSkcId);
        if (!StringUtils.hasText(itemSkcId)) {
            out.put("count", 0);
            return Result.ok(out);
        }
        long markers = paperMarkerService.count(
                new LambdaQueryWrapper<PreparePaperMarker>().eq(PreparePaperMarker::getItemSkcId, itemSkcId));
        long techs = techDataService.count(
                new LambdaQueryWrapper<PrepareTechData>().eq(PrepareTechData::getItemSkcId, itemSkcId));
        out.put("paperMarkers", markers);
        out.put("techData", techs);
        out.put("count", markers + techs);
        return Result.ok(out);
    }
}
