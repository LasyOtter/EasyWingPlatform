package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.entity.ItemSkcPrice;
import com.easywing.platform.scm.item.mapper.ItemSkcMapper;
import com.easywing.platform.scm.item.service.ItemSkcPriceService;
import com.easywing.platform.scm.item.service.ItemSkcService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Objects;

/**
 * 商品 SKC 服务实现
 * <p>
 * 覆盖 {@link ServiceImpl} 的单表 CRUD，植入商品档案校验、审核状态机与价格历史。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemSkcServiceImpl extends ServiceImpl<ItemSkcMapper, ItemSkc> implements ItemSkcService {

    private final ItemSkcPriceService priceService;
    private final com.easywing.platform.scm.item.client.SalesOrderClient salesOrderClient;
    private final com.easywing.platform.scm.item.client.PurchaseItemSkcRefClient purchaseRefClient;
    private final com.easywing.platform.scm.item.client.InventoryItemSkcRefClient inventoryRefClient;
    private final com.easywing.platform.scm.item.client.ProductionItemSkcRefClient productionRefClient;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public ItemSkcServiceImpl(ItemSkcPriceService priceService,
                              com.easywing.platform.scm.item.client.SalesOrderClient salesOrderClient,
                              com.easywing.platform.scm.item.client.PurchaseItemSkcRefClient purchaseRefClient,
                              com.easywing.platform.scm.item.client.InventoryItemSkcRefClient inventoryRefClient,
                              com.easywing.platform.scm.item.client.ProductionItemSkcRefClient productionRefClient,
                              org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.priceService = priceService;
        this.salesOrderClient = salesOrderClient;
        this.purchaseRefClient = purchaseRefClient;
        this.inventoryRefClient = inventoryRefClient;
        this.productionRefClient = productionRefClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== 校验规则 ====================

    /** 主档必填：款号、商品名称 */
    private void validateRequired(ItemSkc e) {
        if (!StringUtils.hasText(e.getItemSkc())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "款号(ItemSkc)必填");
        }
        if (!StringUtils.hasText(e.getItemName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "商品名称(ItemName)必填");
        }
    }

    /** 款号唯一校验（排除自身） */
    private void validateUniqueSkc(ItemSkc e) {
        if (!StringUtils.hasText(e.getItemSkc())) {
            return;
        }
        LambdaQueryWrapper<ItemSkc> q = new LambdaQueryWrapper<>();
        q.eq(ItemSkc::getItemSkc, e.getItemSkc());
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemSkc::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "款号已存在: " + e.getItemSkc());
        }
    }

    /** 价格规则：非负；一口价不高于吊牌价 */
    private void validatePrice(ItemSkc e) {
        double one = e.getOnePrice() == null ? 0 : e.getOnePrice();
        double tag = e.getTagPrice() == null ? 0 : e.getTagPrice();
        double std = e.getStandardPrice() == null ? 0 : e.getStandardPrice();
        if (one < 0 || tag < 0 || std < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "价格不可为负");
        }
        if (tag > 0 && one > tag) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "一口价不可高于吊牌价");
        }
    }

    /** 审核完整性校验：分类、采购年份、季节、价格齐备 */
    private void validateComplete(ItemSkc e) {
        validateRequired(e);
        if (!StringUtils.hasText(e.getSItemClass())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "商品分类(S_ItemClass)未维护，无法审核通过");
        }
        if (!StringUtils.hasText(e.getPoYear())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "采购年份(PoYear)未维护，无法审核通过");
        }
        if (!StringUtils.hasText(e.getSeasonMidAttr()) && !StringUtils.hasText(e.getSeasonPreAttr())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "季节属性未维护，无法审核通过");
        }
        if (e.getTagPrice() == null && e.getStandardPrice() == null) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "价格未维护，无法审核通过");
        }
    }

    // ==================== 覆盖 CRUD 植入业务规则 ====================

    @Override
    public boolean save(ItemSkc entity) {
        validateRequired(entity);
        validateUniqueSkc(entity);
        validatePrice(entity);
        validateDesignColor(entity);
        if (!StringUtils.hasText(entity.getItemStatus())) {
            entity.setItemStatus(ScmStatus.DRAFT);
        }
        return super.save(entity);
    }

    /**
     * 设计与颜色校验（原系统表单语义）：
     * 二者须同时维护或同时为空；维护时颜色必须属于该设计下的开发 BOM。
     */
    private void validateDesignColor(ItemSkc e) {
        boolean hasDs = StringUtils.hasText(e.getDsId());
        boolean hasColor = StringUtils.hasText(e.getColorId());
        if (hasDs != hasColor) {
            throw new BizException(ErrorCode.MISSING_PARAMETER,
                    "设计(DsId)与颜色(ColorId)须同时维护");
        }
        if (!hasDs) {
            return;
        }
        Integer n = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM DS_DevBomHeader
                WHERE DsId = ? AND ColorId = ?
                """, Integer.class, e.getDsId(), e.getColorId());
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "所选颜色不属于该设计的开发 BOM，请先在设计端维护 BOM");
        }
    }

    @Override
    public boolean updateById(ItemSkc entity) {
        ItemSkc old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + entity.getId());
        }
        validateUniqueSkc(entity);
        validatePrice(entity);
        validateDesignColor(entity);
        // 价格发生变化时记录历史快照
        recordPriceHistory(old, entity);
        // 已审核商品被编辑后回退草稿，需重新提交审核
        if (ScmStatus.APPROVED.equals(old.getItemStatus())) {
            entity.setItemStatus(ScmStatus.DRAFT);
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        ItemSkc old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        if (ScmStatus.APPROVED.equals(old.getItemStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已审核商品不可删除");
        }
        // 删除保护：反查采购/库存/生产三域是否仍引用本 SKC
        checkNoCrossServiceReference(String.valueOf(id));
        return super.removeById(id);
    }

    /**
     * 跨服务引用校验：任一下游存在引用即拒绝删除。
     * <p>下游不可用时保守拒绝（无法确认引用情况不应删除）。
     */
    private void checkNoCrossServiceReference(String itemSkcId) {
        long purchase = refCount("采购", () -> purchaseRefClient.count(itemSkcId));
        long inventory = refCount("库存", () -> inventoryRefClient.count(itemSkcId));
        long production = refCount("生产", () -> productionRefClient.count(itemSkcId));
        long total = purchase + inventory + production;
        if (total > 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    String.format("商品已被业务单据引用，禁止删除（采购 %d / 库存 %d / 生产 %d）",
                            purchase, inventory, production));
        }
    }

    /** 调用下游统计引用数；服务不可用时抛错（保守拒绝） */
    private long refCount(String domain, java.util.function.Supplier<com.easywing.platform.scm.common.api.Result<java.util.Map<String, Object>>> call) {
        com.easywing.platform.scm.common.api.Result<java.util.Map<String, Object>> r;
        try {
            r = call.get();
        } catch (Exception ex) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    domain + "服务不可用，无法确认商品引用情况: " + ex.getMessage());
        }
        if (r == null || !r.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    domain + "服务不可用，无法确认商品引用情况: " + (r == null ? "无响应" : r.getMessage()));
        }
        Object v = r.getData() == null ? null : r.getData().get("count");
        return v instanceof Number n ? n.longValue() : 0L;
    }

    // ==================== 审核状态机 ====================

    @Override
    public void submitAudit(String id) {
        ItemSkc e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        if (ScmStatus.PENDING.equals(e.getItemStatus()) || ScmStatus.APPROVED.equals(e.getItemStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "当前状态不可提交审核: " + e.getItemStatus());
        }
        validateRequired(e);
        validatePrice(e);
        e.setItemStatus(ScmStatus.PENDING);
        super.updateById(e);
    }

    @Override
    public void approve(String id, String comment) {
        ItemSkc e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        if (!ScmStatus.PENDING.equals(e.getItemStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审核状态可审核通过");
        }
        validateComplete(e);
        e.setItemStatus(ScmStatus.APPROVED);
        if (StringUtils.hasText(comment)) {
            e.setRemark(comment);
        }
        super.updateById(e);
    }

    @Override
    public void reject(String id, String reason) {
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回原因必填");
        }
        ItemSkc e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        if (!ScmStatus.PENDING.equals(e.getItemStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审核状态可驳回");
        }
        e.setItemStatus(ScmStatus.REJECTED);
        e.setRemark(reason);
        super.updateById(e);
    }

    // ==================== 上下架 ====================

    @Override
    public void changeStatus(String id, boolean enabled) {
        ItemSkc e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "商品不存在: " + id);
        }
        if (enabled) {
            // 上架：需已审核且价格完整
            if (!ScmStatus.APPROVED.equals(e.getItemStatus())) {
                throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已审核商品可上架");
            }
            if (e.getTagPrice() == null && e.getStandardPrice() == null) {
                throw new BizException(ErrorCode.RESOURCE_CONFLICT, "上架前需维护价格");
            }
        }
        if (!enabled) {
            // 下架：不允许存在未完成的销售订单（CANCELLED/COMPLETED 以外均视为未完成）
            long unfinished = unfinishedOrderCount(id);
            if (unfinished > 0) {
                throw new BizException(ErrorCode.RESOURCE_CONFLICT,
                        "该商品存在 " + unfinished + " 张未完成销售订单，不可下架");
            }
        }
        e.setEnabled(enabled);
        super.updateById(e);
    }

    /**
     * 查询商品未完成销售订单数。
     * <p>销售服务不可用时保守拒绝下架（返回 -1 由调用方拦截），避免误下架。
     */
    private long unfinishedOrderCount(String itemSkcId) {
        com.easywing.platform.scm.common.api.Result<java.util.Map<String, Object>> r;
        try {
            r = salesOrderClient.unfinishedBySkc(itemSkcId);
        } catch (Exception ex) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "销售服务不可用，无法确认是否可下架: " + ex.getMessage());
        }
        if (r == null || !r.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    "销售服务不可用，无法确认是否可下架: " + (r == null ? "无响应" : r.getMessage()));
        }
        Object v = r.getData() == null ? null : r.getData().get("unfinishedCount");
        if (v instanceof Number n) {
            return n.longValue();
        }
        return 0;
    }

    // ==================== 价格历史 ====================

    /** 价格发生变化时记录完整价格快照与改价原因 */
    private void recordPriceHistory(ItemSkc old, ItemSkc e) {
        boolean changed = !Objects.equals(old.getTagPrice(), e.getTagPrice())
                || !Objects.equals(old.getStandardPrice(), e.getStandardPrice())
                || !Objects.equals(old.getStandardPrice2(), e.getStandardPrice2())
                || !Objects.equals(old.getOnePrice(), e.getOnePrice())
                || !Objects.equals(old.getTagPriceUnder(), e.getTagPriceUnder());
        if (!changed) {
            return;
        }
        ItemSkcPrice p = new ItemSkcPrice();
        p.setItemSkcId(old.getId());
        p.setItemSkc(old.getItemSkc());
        p.setStandardPrice(e.getStandardPrice() != null ? e.getStandardPrice() : old.getStandardPrice());
        p.setStandardPrice2(e.getStandardPrice2() != null ? e.getStandardPrice2() : old.getStandardPrice2());
        p.setOnePrice(e.getOnePrice() != null ? e.getOnePrice() : old.getOnePrice());
        p.setTagPrice(e.getTagPrice() != null ? e.getTagPrice() : old.getTagPrice());
        p.setTagPriceUnder(e.getTagPriceUnder() != null ? e.getTagPriceUnder() : old.getTagPriceUnder());
        p.setReason(StringUtils.hasText(e.getRemark()) ? e.getRemark() : null);
        priceService.save(p);
    }
}
