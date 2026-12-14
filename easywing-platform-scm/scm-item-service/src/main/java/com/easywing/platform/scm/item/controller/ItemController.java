package com.easywing.platform.scm.item.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.item.dto.ItemQuery;
import com.easywing.platform.scm.item.entity.ItemProp;
import com.easywing.platform.scm.item.entity.ItemPropItemClassCross;
import com.easywing.platform.scm.item.entity.ItemPropItemClassCrossVal;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.entity.ItemSkcPrice;
import com.easywing.platform.scm.item.service.ItemPropItemClassCrossService;
import com.easywing.platform.scm.item.service.ItemPropItemClassCrossValService;
import com.easywing.platform.scm.item.service.ItemPropService;
import com.easywing.platform.scm.item.service.ItemSkcPriceService;
import com.easywing.platform.scm.item.service.ItemSkcService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * 商品控制器
 * <p>
 * 商品档案 CRUD、多条件查询、审核流、上下架与价格历史。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/items")
@Tag(name = "商品管理", description = "商品档案与 SKU 接口")
public class ItemController {

    private final ItemSkcService itemSkcService;
    private final ItemSkcPriceService priceService;
    private final ItemPropService propService;
    private final ItemPropItemClassCrossService crossService;
    private final ItemPropItemClassCrossValService valService;

    public ItemController(ItemSkcService itemSkcService, ItemSkcPriceService priceService,
                          ItemPropService propService,
                          ItemPropItemClassCrossService crossService,
                          ItemPropItemClassCrossValService valService) {
        this.itemSkcService = itemSkcService;
        this.priceService = priceService;
        this.propService = propService;
        this.crossService = crossService;
        this.valService = valService;
    }

    @GetMapping
    @Operation(summary = "商品列表（多条件组合查询，分页）")
    public Result<PageResult<ItemSkc>> list(ItemQuery query) {
        LambdaQueryWrapper<ItemSkc> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(ItemSkc::getItemName, query.getKeyword())
                    .or()
                    .like(ItemSkc::getItemSkc, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getItemSkc())) {
            wrapper.like(ItemSkc::getItemSkc, query.getItemSkc());
        }
        if (StringUtils.hasText(query.getItemName())) {
            wrapper.like(ItemSkc::getItemName, query.getItemName());
        }
        if (StringUtils.hasText(query.getSItemClass())) {
            wrapper.eq(ItemSkc::getSItemClass, query.getSItemClass());
        }
        if (StringUtils.hasText(query.getPoYear())) {
            wrapper.eq(ItemSkc::getPoYear, query.getPoYear());
        }
        if (StringUtils.hasText(query.getSeasonMidAttr())) {
            wrapper.eq(ItemSkc::getSeasonMidAttr, query.getSeasonMidAttr());
        }
        if (StringUtils.hasText(query.getItemStatus())) {
            wrapper.eq(ItemSkc::getItemStatus, query.getItemStatus());
        }
        if (query.getEnabled() != null) {
            wrapper.eq(ItemSkc::getEnabled, query.getEnabled());
        }
        if (query.getMinPrice() != null) {
            wrapper.ge(ItemSkc::getTagPrice, query.getMinPrice());
        }
        if (query.getMaxPrice() != null) {
            wrapper.le(ItemSkc::getTagPrice, query.getMaxPrice());
        }
        // 批量款号（逗号/换行分隔）
        if (StringUtils.hasText(query.getSkuCodes())) {
            List<String> codes = Arrays.stream(query.getSkuCodes().split("[,，\\s]+"))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .toList();
            if (!codes.isEmpty()) {
                wrapper.in(ItemSkc::getItemSkc, codes);
            }
        }
        wrapper.orderByDesc(ItemSkc::getCreateDate);
        Page<ItemSkc> page = itemSkcService.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "商品详情")
    public Result<ItemSkc> detail(@PathVariable String id) {
        ItemSkc entity = itemSkcService.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/prices")
    @Operation(summary = "价格历史")
    public Result<List<ItemSkcPrice>> prices(@PathVariable String id) {
        List<ItemSkcPrice> prices = priceService.list(
                new LambdaQueryWrapper<ItemSkcPrice>()
                        .eq(ItemSkcPrice::getItemSkcId, id)
                        .orderByDesc(ItemSkcPrice::getCreateDate));
        return Result.ok(prices);
    }

    @PostMapping
    @Operation(summary = "新增商品")
    public Result<ItemSkc> create(@RequestBody ItemSkc entity) {
        entity.setId(null);
        itemSkcService.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品")
    public Result<ItemSkc> update(@PathVariable String id, @RequestBody ItemSkc entity) {
        entity.setId(id);
        itemSkcService.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public Result<Void> delete(@PathVariable String id) {
        itemSkcService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "上/下架")
    public Result<Void> changeStatus(@PathVariable String id, @RequestBody ItemStatusRequest request) {
        itemSkcService.changeStatus(id, Boolean.TRUE.equals(request.enabled()));
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交审核（草稿/已驳回 -> 待审核）")
    public Result<Void> submit(@PathVariable String id) {
        itemSkcService.submitAudit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过（待审核 -> 已审核）")
    public Result<Void> approve(@PathVariable String id, @RequestBody ApprovalRequest request) {
        itemSkcService.approve(id, request == null ? null : request.comment());
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核驳回（待审核 -> 已驳回，原因必填）")
    public Result<Void> reject(@PathVariable String id, @RequestBody RejectRequest request) {
        itemSkcService.reject(id, request == null ? null : request.reason());
        return Result.ok();
    }

    @GetMapping("/{id}/props")
    @Operation(summary = "商品属性（按商品分类 S_ItemClass 过滤关联，含属性值，Task 40）")
    public Result<List<ItemPropView>> props(@PathVariable String id) {
        ItemSkc item = requireItem(id);
        if (!StringUtils.hasText(item.getSItemClass())) {
            return Result.ok(List.of());
        }
        List<ItemPropItemClassCross> crosses = crossService.list(
                new LambdaQueryWrapper<ItemPropItemClassCross>()
                        .eq(ItemPropItemClassCross::getItemClass, item.getSItemClass())
                        .orderByAsc(ItemPropItemClassCross::getRankNo)
                        .orderByDesc(ItemPropItemClassCross::getCreateDate));
        return Result.ok(crosses.stream()
                .map(c -> new ItemPropView(c, valService.list(
                        new LambdaQueryWrapper<ItemPropItemClassCrossVal>()
                                .eq(ItemPropItemClassCrossVal::getItemPropItemClassCrossId, c.getId())
                                .orderByAsc(ItemPropItemClassCrossVal::getRankNo))))
                .toList());
    }

    @PostMapping("/{id}/props")
    @Operation(summary = "关联属性到商品分类（属性项必填且需启用）")
    public Result<ItemPropItemClassCross> createProp(@PathVariable String id,
                                                     @RequestBody ItemPropItemClassCross entity) {
        ItemSkc item = requireItem(id);
        if (!StringUtils.hasText(item.getSItemClass())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "商品未设置分类，无法关联属性");
        }
        if (!StringUtils.hasText(entity.getItemPropId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "属性项必填");
        }
        ItemProp prop = propService.getById(entity.getItemPropId());
        if (prop == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "属性项不存在: " + entity.getItemPropId());
        }
        if (Boolean.FALSE.equals(prop.getIsEnabled())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "属性已停用，不可关联: " + prop.getPropName());
        }
        entity.setId(null);
        entity.setItemClass(item.getSItemClass());
        if (!StringUtils.hasText(entity.getItemPropName())) {
            entity.setItemPropName(prop.getPropName());
        }
        crossService.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}/props/{propId}")
    @Operation(summary = "维护商品分类下属性值（propValue 必填，同分组内唯一）")
    public Result<ItemPropItemClassCrossVal> updatePropVal(@PathVariable String id,
                                                           @PathVariable String propId,
                                                           @RequestBody ItemPropItemClassCrossVal entity) {
        ItemSkc item = requireItem(id);
        ItemPropItemClassCross cross = crossService.getOne(
                new LambdaQueryWrapper<ItemPropItemClassCross>()
                        .eq(ItemPropItemClassCross::getItemClass, item.getSItemClass())
                        .eq(ItemPropItemClassCross::getItemPropId, propId), false);
        if (cross == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品分类未关联该属性: " + propId);
        }
        if (StringUtils.hasText(entity.getId())) {
            if (valService.getById(entity.getId()) == null) {
                throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "属性值不存在: " + entity.getId());
            }
            entity.setItemPropItemClassCrossId(cross.getId());
            valService.updateById(entity);
        } else {
            entity.setId(null);
            entity.setItemPropItemClassCrossId(cross.getId());
            valService.save(entity);
        }
        return Result.ok(entity);
    }

    /** 商品档案必存 */
    private ItemSkc requireItem(String id) {
        ItemSkc item = itemSkcService.getById(id);
        if (item == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        return item;
    }

    /** 商品属性视图（属性项 + 属性值列表） */
    public record ItemPropView(ItemPropItemClassCross cross, List<ItemPropItemClassCrossVal> values) {
    }

    /**
     * 上/下架请求
     */
    public record ItemStatusRequest(Boolean enabled) {
    }

    /**
     * 审核通过请求
     */
    public record ApprovalRequest(String comment) {
    }

    /**
     * 审核驳回请求
     */
    public record RejectRequest(String reason) {
    }
}
