package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import com.easywing.platform.scm.purchase.entity.ProductLine;
import com.easywing.platform.scm.purchase.entity.Vendor;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 采购订单 Mapper
 * <p>
 * 原注解式关联 SQL 已改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * 本服务实体（{@link ProductHeader} / {@link ProductLine} / {@link Vendor}）走 {@code LambdaQueryWrapper}；
 * 跨服务表（DS_ItemSkc / BASE_Color / PDC_OrderAllot / FNC_CostAccountHeader / Sys_Config）
 * 通过 {@link PurchaseLookupExt} 轻量实体 + {@code QueryWrapper} 查询，返回 {@code Map} 的方法保持原有列别名。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ProductHeaderMapper extends BaseMapper<ProductHeader> {

    String CONFIG_CODE_PRODUCT_COM = "PO_PRODUCT_COM";
    DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 采购单打印明细（原 {@code Print_PurOrder}、{@code Print_PurOrder2}、{@code CostOrder_Print}）。
     */
    default List<Map<String, Object>> selectPrintLines(@Param("headId") String headId) {
        List<ProductLine> lines =
                com.baomidou.mybatisplus.extension.toolkit.Db.list(new LambdaQueryWrapper<ProductLine>()
                        .eq(ProductLine::getHeadId, headId)
                        .orderByAsc(ProductLine::getLineId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        // 批量回填 SKC / 颜色（跨服务表 DS_ItemSkc / BASE_Color）
        Set<String> skcIds = new LinkedHashSet<>();
        for (ProductLine pl : lines) {
            if (pl.getItemSkcId() != null) {
                skcIds.add(pl.getItemSkcId());
            }
        }
        Map<String, Map<String, Object>> skcById = querySkcByIds(skcIds);
        Map<String, Map<String, Object>> colorById = queryColorByIds(collectColorIds(skcById.values()));

        List<Map<String, Object>> rows = new ArrayList<>(lines.size());
        for (ProductLine pl : lines) {
            Map<String, Object> skc = pl.getItemSkcId() == null ? null : skcById.get(pl.getItemSkcId());
            Object colorId = skc == null ? null : ciGet(skc, "ColorId");
            Map<String, Object> col = colorId == null ? null : colorById.get(String.valueOf(colorId));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", pl.getLineId());
            row.put("itemSkcId", pl.getItemSkcId());
            row.put("itemSkc", skc == null ? null : ciGet(skc, "ItemSkc"));
            row.put("itemName", skc == null ? null : ciGet(skc, "ItemName"));
            row.put("colorNames", col == null ? null : ciGet(col, "Name"));
            row.put("sizeGroup", skc == null ? null : ciGet(skc, "SizeGroup"));
            row.put("qtyXS", pl.getQtyXS());
            row.put("qtyS", pl.getQtyS());
            row.put("qtyM", pl.getQtyM());
            row.put("qtyL", pl.getQtyL());
            row.put("qtyXL", pl.getQtyXL());
            row.put("qtyXXL", pl.getQtyXXL());
            row.put("qtyXXXL", pl.getQtyXXXL());
            row.put("qtyXXXXL", pl.getQtyXXXXL());
            row.put("qtyXXXXXL", pl.getQtyXXXXXL());
            row.put("qtyFreeSize", pl.getQtyFreeSize());
            row.put("qtyTotal", pl.getQtyTotal());
            row.put("poUnitPrice", pl.getPoUnitPrice());
            // IFNULL(pl.Qty_Total, 0) * IFNULL(pl.PoUnitPrice, 0)
            double qty = pl.getQtyTotal() == null ? 0d : pl.getQtyTotal();
            double price = pl.getPoUnitPrice() == null ? 0d : pl.getPoUnitPrice();
            row.put("lineAmt", qty * price);
            rows.add(row);
        }
        return rows;
    }

    /**
     * 按 SKC 反查最近一张已审、生产中、已分配工厂的制单号（撞款合同场景，原 LIMIT 1 单值查询）。
     */
    default List<String> selectOrderNumBySkc(@Param("skcCode") String skcCode) {
        // 1) DS_ItemSkc：ItemSkc 或 ItemSpu 命中
        List<Map<String, Object>> skcs = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select("Id AS Id")
                        .and(w -> w.eq("ItemSkc", skcCode).or().eq("ItemSpu", skcCode)));
        if (skcs.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> skcIds = new LinkedHashSet<>();
        for (Map<String, Object> skc : skcs) {
            Object id = ciGet(skc, "Id");
            if (id != null) {
                skcIds.add(String.valueOf(id));
            }
        }
        // 2) PO_ProductLine：PoStatus = '正常' 且 SKC 命中
        List<ProductLine> lines =
                com.baomidou.mybatisplus.extension.toolkit.Db.list(new LambdaQueryWrapper<ProductLine>()
                        .select(ProductLine::getLineId, ProductLine::getHeadId, ProductLine::getItemSkcId)
                        .eq(ProductLine::getPoStatus, "正常")
                        .in(ProductLine::getItemSkcId, skcIds));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> headIds = new LinkedHashSet<>();
        for (ProductLine pl : lines) {
            if (pl.getHeadId() != null) {
                headIds.add(pl.getHeadId());
            }
        }
        // 3) PO_ProductHeader：AuditStatus = 3（已审）、OrderStatus <> 3（非驳回）
        List<ProductHeader> headers = this.selectList(new LambdaQueryWrapper<ProductHeader>()
                .select(ProductHeader::getHeadId, ProductHeader::getOrderNum, ProductHeader::getCreateDate)
                .in(ProductHeader::getHeadId, headIds)
                .ne(ProductHeader::getOrderStatus, 3)
                .eq(ProductHeader::getAuditStatus, 3));
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> orderNums = new LinkedHashSet<>();
        for (ProductHeader ph : headers) {
            if (ph.getOrderNum() != null) {
                orderNums.add(ph.getOrderNum());
            }
        }
        if (orderNums.isEmpty()) {
            return new ArrayList<>();
        }
        // 4) PDC_OrderAllot：AuditStatus = 3 且 VdId IS NOT NULL
        List<Map<String, Object>> allocs = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select("Id AS Id", "OrderNum AS OrderNum", "VdId AS VdId")
                        .in("OrderNum", orderNums)
                        .eq("AuditStatus", 3)
                        .isNotNull("VdId"));
        Set<String> allocatedOrderNums = new LinkedHashSet<>();
        for (Map<String, Object> oa : allocs) {
            Object on = ciGet(oa, "OrderNum");
            if (on != null) {
                allocatedOrderNums.add(String.valueOf(on));
            }
        }
        if (allocatedOrderNums.isEmpty()) {
            return new ArrayList<>();
        }
        // 5) 取 CreateDate 最小的一条（原 ORDER BY ph.CreateDate LIMIT 1）
        List<ProductHeader> matched = new ArrayList<>();
        for (ProductHeader ph : headers) {
            if (ph.getOrderNum() != null && allocatedOrderNums.contains(ph.getOrderNum())) {
                matched.add(ph);
            }
        }
        matched.sort(
                Comparator.comparing(ProductHeader::getCreateDate, Comparator.nullsFirst(Comparator.naturalOrder())));
        List<String> out = new ArrayList<>();
        if (!matched.isEmpty()) {
            out.add(matched.get(0).getOrderNum());
        }
        return out;
    }

    /**
     * 采购合同（撞款）打印明细（原 {@code PO/Product/Print_PoContract_ZK}）。
     * <p>单价倍数子查询、DATE_FORMAT 与所有列别名均保持原样；参数 orderNum 对应原 {@code ?}。
     */
    default List<Map<String, Object>> selectContractPrintLines(@Param("orderNum") String orderNum) {
        List<ProductHeader> headers = this.selectList(new LambdaQueryWrapper<ProductHeader>()
                .select(ProductHeader::getHeadId, ProductHeader::getOrderNum, ProductHeader::getOrderCategory)
                .eq(ProductHeader::getOrderNum, orderNum));
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        ProductHeader ph = headers.get(0);
        List<ProductLine> lines =
                com.baomidou.mybatisplus.extension.toolkit.Db.list(new LambdaQueryWrapper<ProductLine>()
                        .eq(ProductLine::getHeadId, ph.getHeadId())
                        .eq(ProductLine::getPoStatus, "正常")
                        .orderByAsc(ProductLine::getLineId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        // 单价倍数：Sys_Config.PO_PRODUCT_COM.ParaValue2，缺省 1
        BigDecimal priceTimes = queryPriceTimes();

        Set<String> skcIds = new LinkedHashSet<>();
        for (ProductLine pl : lines) {
            if (pl.getItemSkcId() != null) {
                skcIds.add(pl.getItemSkcId());
            }
        }
        Map<String, Map<String, Object>> skcById = querySkcByIds(skcIds);
        Map<String, Map<String, Object>> colorById = queryColorByIds(collectColorIds(skcById.values()));
        // 成本单：FNC_CostAccountHeader.BillNo = OrderNum AND SkcCode = skc.ItemSkc
        Set<String> skcCodes = new LinkedHashSet<>();
        for (Map<String, Object> skc : skcById.values()) {
            Object code = ciGet(skc, "ItemSkc");
            if (code != null) {
                skcCodes.add(String.valueOf(code));
            }
        }
        Map<String, Map<String, Object>> costBySkcCode = queryCostByBillAndSkc(orderNum, skcCodes);

        List<Map<String, Object>> rows = new ArrayList<>(lines.size());
        for (ProductLine pl : lines) {
            Map<String, Object> skc = pl.getItemSkcId() == null ? null : skcById.get(pl.getItemSkcId());
            Object colorId = skc == null ? null : ciGet(skc, "ColorId");
            Map<String, Object> col = colorId == null ? null : colorById.get(String.valueOf(colorId));
            Object itemSkc = skc == null ? null : ciGet(skc, "ItemSkc");
            Map<String, Object> cah = itemSkc == null ? null : costBySkcCode.get(String.valueOf(itemSkc));
            BigDecimal newCost = toDecimal(cah == null ? null : ciGet(cah, "NewCost"));
            BigDecimal billCost = toDecimal(cah == null ? null : ciGet(cah, "BillCost"));
            BigDecimal cost = newCost != null ? newCost : billCost;
            double qtyTotal = pl.getQtyTotal() == null ? 0d : pl.getQtyTotal();
            BigDecimal price = round2(priceTimes.multiply(cost == null ? BigDecimal.ZERO : cost));
            BigDecimal poAmt = round2(BigDecimal.valueOf(qtyTotal).multiply(price));
            boolean containTax = cah != null && isTrue(ciGet(cah, "IsContainTax"));

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", pl.getLineId());
            row.put("orderNum", ph.getOrderNum());
            row.put("orderCategory", ph.getOrderCategory());
            row.put("itemSpu", skc == null ? null : ciGet(skc, "ItemSpu"));
            row.put("itemSkc", itemSkc);
            row.put("colorName", col == null ? null : ciGet(col, "Name"));
            row.put("colorCode", col == null ? null : ciGet(col, "Code"));
            row.put("remark", pl.getRemark());
            row.put("contractRemark", pl.getContractRemark());
            row.put("qtyXS", pl.getQtyXS());
            row.put("qtyS", pl.getQtyS());
            row.put("qtyM", pl.getQtyM());
            row.put("qtyL", pl.getQtyL());
            row.put("qtyXL", pl.getQtyXL());
            row.put("qtyXXL", pl.getQtyXXL());
            row.put("qtyXXXL", pl.getQtyXXXL());
            row.put("qtyXXXXL", pl.getQtyXXXXL());
            row.put("qtyFreeSize", pl.getQtyFreeSize());
            row.put("qtyTotal", pl.getQtyTotal());
            // DATE_FORMAT(COALESCE(NewReqStorageDate, ReqStorageDate), '%Y-%m-%d')
            LocalDateTime reqDate =
                    pl.getNewReqStorageDate() != null ? pl.getNewReqStorageDate() : pl.getReqStorageDate();
            row.put("reqStorageDate", reqDate == null ? null : reqDate.format(DATE_FMT));
            row.put("priceTimes", priceTimes.doubleValue());
            row.put("price", price.doubleValue());
            row.put("poAmt", poAmt.doubleValue());
            row.put("isContainTaxText", containTax ? "是" : "否");
            rows.add(row);
        }
        return rows;
    }

    /**
     * 采购合同乙方（订单分配的供应商，名称优先 FncVdName）信息，原 LIMIT 1。
     */
    default List<Map<String, Object>> selectContractVendor(@Param("orderNum") String orderNum) {
        // 订单头存在性：JOIN PO_ProductHeader ph ON ph.OrderNum = oa.OrderNum
        boolean headerExists =
                this.selectCount(new LambdaQueryWrapper<ProductHeader>().eq(ProductHeader::getOrderNum, orderNum)) > 0;
        if (!headerExists) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> allocs = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select(
                                "VdId AS vdId",
                                "Merchandiser AS merchandiser",
                                "VdConfirmDateFirst AS vdConfirmDateFirst")
                        .eq("OrderNum", orderNum));
        if (allocs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> oa = allocs.get(0);
        Object vdIdObj = ciGet(oa, "vdId");
        if (vdIdObj == null) {
            return new ArrayList<>();
        }
        String vdId = String.valueOf(vdIdObj);
        Vendor vd = com.baomidou.mybatisplus.extension.toolkit.Db.getOne(new LambdaQueryWrapper<Vendor>()
                .select(
                        Vendor::getId,
                        Vendor::getVdName,
                        Vendor::getFncVdName,
                        Vendor::getVdShortName,
                        Vendor::getAddr,
                        Vendor::getSalesman,
                        Vendor::getPhone,
                        Vendor::getMobilePhone)
                .eq(Vendor::getId, vdId));
        if (vd == null) {
            return new ArrayList<>();
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("vdId", oa == null ? null : ciGet(oa, "vdId"));
        row.put("merchandiser", oa == null ? null : ciGet(oa, "merchandiser"));
        row.put("vdConfirmDateFirst", oa == null ? null : ciGet(oa, "vdConfirmDateFirst"));
        row.put("vdName", vd.getVdName());
        row.put("_vdName", vd.getFncVdName() != null ? vd.getFncVdName() : vd.getVdName());
        row.put("vdShortName", vd.getVdShortName());
        row.put("addr", vd.getAddr());
        row.put("salesman", vd.getSalesman());
        row.put("phone", vd.getPhone());
        row.put("mobilePhone", vd.getMobilePhone());
        return Collections.singletonList(row);
    }

    // ==================== 内部查询 / 工具 ====================

    /** 批量查 DS_ItemSkc（ItemSkc / ItemName / SizeGroup / ColorId / ItemSpu） */
    private static Map<String, Map<String, Object>> querySkcByIds(Set<String> skcIds) {
        Map<String, Map<String, Object>> out = new HashMap<>();
        if (skcIds.isEmpty()) {
            return out;
        }
        List<Map<String, Object>> rows = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select(
                                "Id AS Id",
                                "ItemSkc AS ItemSkc",
                                "ItemSpu AS ItemSpu",
                                "ItemName AS ItemName",
                                "SizeGroup AS SizeGroup",
                                "ColorId AS ColorId")
                        .in("Id", skcIds));
        for (Map<String, Object> r : rows) {
            Object id = ciGet(r, "Id");
            if (id != null) {
                out.put(String.valueOf(id), r);
            }
        }
        return out;
    }

    /** 从 SKC 行集合里收集 ColorId */
    private static Set<String> collectColorIds(Iterable<Map<String, Object>> skcs) {
        Set<String> ids = new LinkedHashSet<>();
        for (Map<String, Object> s : skcs) {
            Object c = ciGet(s, "ColorId");
            if (c != null) {
                ids.add(String.valueOf(c));
            }
        }
        return ids;
    }

    /** 批量查 BASE_Color（Name / Code） */
    private static Map<String, Map<String, Object>> queryColorByIds(Set<String> colorIds) {
        Map<String, Map<String, Object>> out = new HashMap<>();
        if (colorIds.isEmpty()) {
            return out;
        }
        List<Map<String, Object>> rows = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select("Id AS Id", "Name AS Name", "Code AS Code")
                        .in("Id", colorIds));
        for (Map<String, Object> r : rows) {
            Object id = ciGet(r, "Id");
            if (id != null) {
                out.put(String.valueOf(id), r);
            }
        }
        return out;
    }

    /** 单价倍数：Sys_Config.ParaCode = 'PO_PRODUCT_COM' 的 ParaValue2，缺失时取 1 */
    private static BigDecimal queryPriceTimes() {
        Map<String, Object> cfg = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>getMap(
                new QueryWrapper<Map<String, Object>>()
                        .select("ParaValue2 AS ParaValue2")
                        .eq("ParaCode", CONFIG_CODE_PRODUCT_COM)
                        .orderByAsc("Id"));
        BigDecimal v = toDecimal(cfg == null ? null : ciGet(cfg, "ParaValue2"));
        return v != null ? v : BigDecimal.ONE;
    }

    /** 成本单：FNC_CostAccountHeader.BillNo = orderNum AND SkcCode IN skcCodes（取首条） */
    private static Map<String, Map<String, Object>> queryCostByBillAndSkc(String orderNum, Set<String> skcCodes) {
        Map<String, Map<String, Object>> out = new HashMap<>();
        if (skcCodes.isEmpty()) {
            return out;
        }
        List<Map<String, Object>> rows = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select(
                                "SkcCode AS SkcCode",
                                "NewCost AS NewCost",
                                "BillCost AS BillCost",
                                "IsContainTax AS IsContainTax")
                        .eq("BillNo", orderNum)
                        .in("SkcCode", skcCodes));
        for (Map<String, Object> r : rows) {
            Object skcCode = ciGet(r, "SkcCode");
            if (skcCode != null) {
                out.putIfAbsent(String.valueOf(skcCode), r);
            }
        }
        return out;
    }

    static Object ciGet(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    static BigDecimal toDecimal(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof BigDecimal b) {
            return b;
        }
        if (v instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
            return null;
        }
        return new BigDecimal(s);
    }

    static BigDecimal round2(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    static boolean isTrue(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean b) {
            return b;
        }
        if (v instanceof Number n) {
            return n.intValue() == 1;
        }
        String s = String.valueOf(v).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }
}
