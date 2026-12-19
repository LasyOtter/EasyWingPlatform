package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.easywing.platform.scm.production.entity.ApplyPoCloseDate;
import com.easywing.platform.scm.production.entity.ApplyStorageDate;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;
import com.easywing.platform.scm.production.entity.Exception;
import com.easywing.platform.scm.production.entity.MarkupApplyHeader;
import com.easywing.platform.scm.production.entity.MarkupApplyLine;
import com.easywing.platform.scm.production.entity.OrderAllot;
import com.easywing.platform.scm.production.entity.ReserveStorageHeader;
import com.easywing.platform.scm.production.entity.StorageOrderLine;
import com.easywing.platform.scm.production.mapper.TableQuery.W;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 供应商协同门户 Mapper（原 {@code VdPortalController} 的直接 SQL 访问）。
 * <p>
 * 所有列表类查询都带 {@code vdId} 条件以实现供应商数据隔离；
 * 分页参数以 limit/offset 绑定，Map 结果使用显式别名保持原前端契约。
 * <p>
 * 查询类方法均为 default 方法：本服务有实体的表走 MyBatis-Plus 单表 Wrapper（{@code SqlHelper.execute} 取对应
 * {@code BaseMapper}），无实体的共享表走 {@link TableQuery} 单表查询，多表关联/聚合/动态条件在 Java 内存合并；
 * 写操作（INSERT/UPDATE/DELETE）保留注解 SQL。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface VdPortalMapper {

    // ==================== 内存合并工具 ====================

    /** 与 SQL CONCAT 一致（任一为 null 整体 null） */
    private static String cat(Object a, String sep, Object b) {
        return a == null || b == null ? null : a + sep + b;
    }

    private static String s(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static Integer i(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Boolean b) {
            return b ? 1 : 0;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        return Integer.valueOf(String.valueOf(v));
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }

    private static String nvl(String v) {
        return v == null ? "" : v;
    }

    private static boolean isBlank(String v) {
        return v == null || v.trim().isEmpty();
    }

    /** 大小写无关取行值 */
    private static Object g(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static String gs(Map<String, Object> row, String key) {
        return s(g(row, key));
    }

    private static LocalDateTime dt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof LocalDateTime ldt) {
            return ldt;
        }
        if (v instanceof LocalDate ld) {
            return ld.atStartOfDay();
        }
        String str = String.valueOf(v).trim();
        if (str.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(str.length() == 10 ? str + "T00:00:00" : str.replace(' ', 'T'));
    }

    private static String day(Object v) {
        LocalDateTime d = dt(v);
        if (d != null) {
            return d.toLocalDate().toString();
        }
        if (v == null) {
            return null;
        }
        String str = String.valueOf(v);
        return str.length() >= 10 ? str.substring(0, 10) : str;
    }

    /** 按别名构造行 Map（保持列顺序） */
    private static Map<String, Object> rowMap(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int j = 0; j + 1 < kv.length; j += 2) {
            m.put(String.valueOf(kv[j]), kv[j + 1]);
        }
        return m;
    }

    private static Map<String, Object> toRow(Map<String, Object> src, String... aliases) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int j = 0; j + 1 < aliases.length; j += 2) {
            m.put(aliases[j], g(src, aliases[j + 1]));
        }
        return m;
    }

    /** 按批 IN 查询，规避超大 IN 列表 */
    private static <T, K> List<T> inBatches(Collection<K> keys, int batch, Function<Collection<K>, List<T>> fn) {
        List<T> out = new ArrayList<>();
        if (keys == null || keys.isEmpty()) {
            return out;
        }
        List<K> list = new ArrayList<>(keys);
        for (int j = 0; j < list.size(); j += batch) {
            out.addAll(fn.apply(list.subList(j, Math.min(j + batch, list.size()))));
        }
        return out;
    }

    /** 内存分页（LIMIT/OFFSET 语义；offset 超出范围返回空） */
    private static <T> List<T> slice(List<T> list, int limit, int offset) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        int from = Math.max(offset, 0);
        if (from >= list.size()) {
            return new ArrayList<>();
        }
        int to = limit < 0 ? list.size() : Math.min(list.size(), from + limit);
        return new ArrayList<>(list.subList(from, to));
    }

    private static <T, R> Set<R> colSet(Collection<T> list, Function<T, R> fn) {
        Set<R> set = new HashSet<>();
        if (list != null) {
            for (T t : list) {
                R r = fn.apply(t);
                if (r != null) {
                    set.add(r);
                }
            }
        }
        return set;
    }

    private static <T, K, V> Map<K, V> indexBy(List<T> list, Function<T, K> k, Function<T, V> v) {
        Map<K, V> m = new HashMap<>();
        for (T t : list) {
            K key = k.apply(t);
            if (key != null) {
                m.putIfAbsent(key, v.apply(t));
            }
        }
        return m;
    }

    private static <T, K, V> Map<K, V> indexByLast(List<T> list, Function<T, K> k, Function<T, V> v) {
        Map<K, V> m = new HashMap<>();
        for (T t : list) {
            K key = k.apply(t);
            if (key != null) {
                m.put(key, v.apply(t));
            }
        }
        return m;
    }

    // ---------- 实体 BaseMapper 访问 ----------

    private static <T, R> R m(
            Class<T> entity, com.baomidou.mybatisplus.core.toolkit.support.SFunction<BaseMapper<T>, R> fn) {
        return SqlHelper.execute(entity, fn);
    }

    private static <T> List<T> listOf(
            Class<T> entity, com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<T> qw) {
        return m(entity, b -> b.selectList(qw));
    }

    private static <T> long countOf(
            Class<T> entity, com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<T> qw) {
        Long c = m(entity, b -> b.selectCount(qw));
        return c == null ? 0L : c;
    }

    // ---------- 共享表 Wrapper 查询（无实体表，经 TableQuery 单表查询） ----------

    /** 某供应商被分配（PDC_OrderAllot.VdId）的制单号集合 */
    private static Set<String> allottedNums(String vdId) {
        if (vdId == null) {
            return Set.of();
        }
        return colSet(
                listOf(
                        OrderAllot.class,
                        Wrappers.<OrderAllot>lambdaQuery()
                                .select(OrderAllot::getOrderNum)
                                .eq(OrderAllot::getVdId, vdId)),
                OrderAllot::getOrderNum);
    }

    private static List<Map<String, Object>> poHeadersByNums(Collection<String> nums) {
        return inBatches(
                nums,
                500,
                chunk -> TableQuery.select(
                        "HeadId, OrderNum, OrderCategory, OrderStatus, PoQtyTotal, SkcCountTotal, ReqStorageDateMin, "
                                + "ReqStorageDateMax, Merchandiser, CreateDate, AcctStatus",
                        "PO_ProductHeader",
                        W.of().in("OrderNum", chunk)));
    }

    private static Map<String, Map<String, Object>> poHeaderMap(Collection<String> nums) {
        return indexByLast(poHeadersByNums(nums), r -> gs(r, "OrderNum"), r -> r);
    }

    private static List<Map<String, Object>> productLinesByHeadIds(Collection<String> headIds) {
        return inBatches(
                headIds,
                500,
                chunk -> TableQuery.select(
                        "LineId, HeadId, ItemSkcId, Qty_XS, Qty_S, Qty_M, Qty_L, Qty_XL, Qty_XXL, Qty_XXXL, Qty_XXXXL, "
                                + "Qty_XXXXXL, Qty_FreeSize, Qty_Total, PoStatus, NewReqStorageDate, ReqStorageDate, "
                                + "StorageOntimeDate, HqRtScheduleStatus, HqRtSampleScheduleStatus, HqRtReqStorageDate, "
                                + "HqRtReqStorageDateHis, HqRtExceptionBeginDate, HqRtExceptionCompleteDate, "
                                + "HqRtExceptionTimeSpent, HqRtSampleExceptionBeginDate, HqRtSampleExceptionCompleteDate, "
                                + "HqRtSampleExceptionTimeSpent, StorageQty",
                        "PO_ProductLine",
                        W.of().in("HeadId", chunk)));
    }

    private static List<Map<String, Object>> productLinesByIds(Collection<String> lineIds) {
        return inBatches(
                lineIds,
                500,
                chunk -> TableQuery.select(
                        "LineId, HeadId, ItemSkcId, Qty_XS, Qty_S, Qty_M, Qty_L, Qty_XL, Qty_XXL, Qty_XXXL, Qty_XXXXL, "
                                + "Qty_XXXXXL, Qty_FreeSize, Qty_Total, PoStatus, NewReqStorageDate, ReqStorageDate, "
                                + "StorageOntimeDate, HqRtScheduleStatus, HqRtSampleScheduleStatus, HqRtReqStorageDate, "
                                + "HqRtReqStorageDateHis, HqRtExceptionBeginDate, HqRtExceptionCompleteDate, "
                                + "HqRtExceptionTimeSpent, HqRtSampleExceptionBeginDate, HqRtSampleExceptionCompleteDate, "
                                + "HqRtSampleExceptionTimeSpent, StorageQty",
                        "PO_ProductLine",
                        W.of().in("LineId", chunk)));
    }

    private static Map<String, Map<String, Object>> itemSkcMap(Collection<String> ids) {
        return indexByLast(
                inBatches(
                        ids,
                        500,
                        chunk -> TableQuery.select(
                                "Id, ItemSpu, ItemSkc, ItemName, ColorId", "DS_ItemSkc", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
    }

    private static Map<String, Map<String, Object>> colorMap(Collection<String> ids) {
        return indexByLast(
                inBatches(ids, 500, chunk -> TableQuery.select("Id, Name, Code", "BASE_Color", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
    }

    private static Map<String, Map<String, Object>> vendorMap(Collection<String> ids) {
        return indexByLast(
                inBatches(
                        ids,
                        500,
                        chunk -> TableQuery.select(
                                "Id, VdShortName, VdCategory, VdCodeOld, VdName, MtrVdLevel",
                                "VD_Vendor",
                                W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
    }

    private static Map<String, Map<String, Object>> materielCodeMap(Collection<String> ids) {
        return indexByLast(
                inBatches(
                        ids,
                        500,
                        chunk -> TableQuery.select(
                                "Id, MtrId, ItemCode, ItemName", "MTR_MaterielCode", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
    }

    private static Map<String, Map<String, Object>> materielMap(Collection<String> ids) {
        return indexByLast(
                inBatches(
                        ids,
                        500,
                        chunk -> TableQuery.select("Id, MtrName, MtrUnit", "MTR_Materiel", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
    }

    private static Map<String, Map<String, Object>> warehouseMap(Collection<String> ids) {
        return indexByLast(
                inBatches(
                        ids,
                        500,
                        chunk -> TableQuery.select(
                                "Id, WarehouseName, IsEnabled", "MTR_Warehouse", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
    }

    /** 供应商被分配的订单 → 制单行 / 抬头（按 orderNum 模糊过滤） */
    private static List<Map<String, Object>> ownedProductLines(Set<String> allotted, String orderNum) {
        if (allotted.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> headers = poHeaderMap(allotted);
        List<String> headIds = headers.values().stream()
                .filter(h -> isBlank(orderNum) || nvl(gs(h, "OrderNum")).contains(orderNum))
                .map(h -> gs(h, "HeadId"))
                .filter(Objects::nonNull)
                .toList();
        return headIds.isEmpty() ? new ArrayList<>() : productLinesByHeadIds(headIds);
    }

    private static long countOrderAllotByOrderNumAndVd0(String orderNum, String vdId) {
        return countOf(
                OrderAllot.class,
                Wrappers.<OrderAllot>lambdaQuery()
                        .eq(OrderAllot::getOrderNum, orderNum)
                        .eq(OrderAllot::getVdId, vdId));
    }

    private static long countOrderAllotByOrderNum0(String orderNum) {
        return countOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getOrderNum, orderNum));
    }

    // ==================== 概览 ====================

    default long countOrdersByVd(@Param("vdId") String vdId) {
        return countOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getVdId, vdId));
    }

    default long countUnconfirmedByVd(@Param("vdId") String vdId) {
        return countOf(
                OrderAllot.class,
                Wrappers.<OrderAllot>lambdaQuery()
                        .eq(OrderAllot::getVdId, vdId)
                        .and(w -> w.isNull(OrderAllot::getIsVdConfirm).or().eq(OrderAllot::getIsVdConfirm, false)));
    }

    default long countProducingByVd(@Param("vdId") String vdId) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        return poHeadersByNums(nums).stream()
                .filter(h -> i(g(h, "OrderStatus")) != null && i(g(h, "OrderStatus")) == 1)
                .count();
    }

    default long countPendingStorageByVd(@Param("vdId") String vdId) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        List<ReserveStorageHeader> heads = inBatches(
                nums,
                500,
                chunk -> listOf(
                        ReserveStorageHeader.class,
                        Wrappers.<ReserveStorageHeader>lambdaQuery().in(ReserveStorageHeader::getOrderNum, chunk)));
        if (heads.isEmpty()) {
            return 0;
        }
        // JOIN PO_ProductHeader ON OrderNum JOIN PDC_OrderAllot ON ph.OrderNum：按「制单号命中订单抬头」的预约单条数计
        Set<String> hit =
                colSet(poHeadersByNums(colSet(heads, ReserveStorageHeader::getOrderNum)), h -> gs(h, "OrderNum"));
        return heads.stream()
                .filter(h -> h.getOrderNum() != null && hit.contains(h.getOrderNum()))
                .count();
    }

    // ==================== 大货订单 ====================

    default long countOrders(
            @Param("vdId") String vdId, @Param("orderNum") String orderNum, @Param("orderStatus") Integer orderStatus) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        return poHeadersByNums(nums).stream()
                .filter(h -> isBlank(orderNum) || nvl(gs(h, "OrderNum")).contains(orderNum))
                .filter(h -> orderStatus == null || Objects.equals(i(g(h, "OrderStatus")), orderStatus))
                .count();
    }

    default List<Map<String, Object>> selectOrders(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("orderStatus") Integer orderStatus,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        List<OrderAllot> allocs =
                listOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getVdId, vdId));
        if (allocs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> headers = poHeaderMap(colSet(allocs, OrderAllot::getOrderNum));
        List<Map<String, Object>> out = new ArrayList<>();
        for (OrderAllot oa : allocs) {
            Map<String, Object> h = headers.get(oa.getOrderNum());
            if (h == null) {
                continue;
            }
            if (!isBlank(orderNum) && !nvl(gs(h, "OrderNum")).contains(orderNum)) {
                continue;
            }
            if (orderStatus != null && !Objects.equals(i(g(h, "OrderStatus")), orderStatus)) {
                continue;
            }
            out.add(rowMap(
                    "orderNum", g(h, "OrderNum"),
                    "orderCategory", g(h, "OrderCategory"),
                    "orderStatus", g(h, "OrderStatus"),
                    "poQtyTotal", g(h, "PoQtyTotal"),
                    "skcCount", g(h, "SkcCountTotal"),
                    "reqStorageDateMin", g(h, "ReqStorageDateMin"),
                    "reqStorageDateMax", g(h, "ReqStorageDateMax"),
                    "merchandiser", g(h, "Merchandiser"),
                    "allotId", oa.getId(),
                    "processCatagory", oa.getProcessCatagory(),
                    "isVdConfirm", oa.getIsVdConfirm() == null ? 0 : (oa.getIsVdConfirm() ? 1 : 0),
                    "vdConfirmUser", oa.getVdConfirmUser(),
                    "vdConfirmDate", oa.getVdConfirmDate(),
                    "isVdConfirmFirst", oa.getIsVdConfirmFirst() == null ? 0 : (oa.getIsVdConfirmFirst() ? 1 : 0),
                    "vdConfirmDateFirst", oa.getVdConfirmDateFirst(),
                    "poDate", g(h, "CreateDate")));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "poDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    default List<Map<String, Object>> selectOrderLines(@Param("orderNum") String orderNum) {
        List<Map<String, Object>> out = new ArrayList<>();
        Set<String> headIds = colSet(
                TableQuery.select("HeadId", "PO_ProductHeader", W.of().eq("OrderNum", orderNum)), h -> gs(h, "HeadId"));
        if (headIds.isEmpty()) {
            return out;
        }
        List<Map<String, Object>> lines = productLinesByHeadIds(headIds);
        Map<String, Map<String, Object>> skcs = itemSkcMap(colSet(lines, l -> gs(l, "ItemSkcId")));
        Map<String, Map<String, Object>> colors = colorMap(colSet(skcs.values(), c -> gs(c, "ColorId")));
        for (Map<String, Object> pl : lines) {
            Map<String, Object> sk = skcs.get(gs(pl, "ItemSkcId"));
            Map<String, Object> c = sk == null ? null : colors.get(gs(sk, "ColorId"));
            out.add(rowMap(
                    "lineId", g(pl, "LineId"),
                    "itemSkc", sk == null ? null : g(sk, "ItemSkc"),
                    "itemSpu", sk == null ? null : g(sk, "ItemSpu"),
                    "itemName", sk == null ? null : g(sk, "ItemName"),
                    "colorName", c == null ? null : gs(c, "Name"),
                    "qtyXS", g(pl, "Qty_XS"),
                    "qtyS", g(pl, "Qty_S"),
                    "qtyM", g(pl, "Qty_M"),
                    "qtyL", g(pl, "Qty_L"),
                    "qtyXL", g(pl, "Qty_XL"),
                    "qtyXXL", g(pl, "Qty_XXL"),
                    "qtyXXXL", g(pl, "Qty_XXXL"),
                    "qtyXXXXL", g(pl, "Qty_XXXXL"),
                    "qtyXXXXXL", g(pl, "Qty_XXXXXL"),
                    "qtyFreeSize", g(pl, "Qty_FreeSize"),
                    "qtyTotal", g(pl, "Qty_Total"),
                    "poStatus", g(pl, "PoStatus"),
                    "reqStorageDate", g(pl, "NewReqStorageDate")));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> (String) g(r, "itemSkc"), Comparator.nullsFirst(String::compareTo)));
        return out;
    }

    default long countOrderAllotByOrderNumAndVd(@Param("orderNum") String orderNum, @Param("vdId") String vdId) {
        return countOrderAllotByOrderNumAndVd0(orderNum, vdId);
    }

    default String selectAllotOwnerVd(@Param("id") String id) {
        List<OrderAllot> l =
                listOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getId, id));
        return l.isEmpty() ? null : l.get(0).getVdId();
    }

    default Map<String, Object> selectOrderConfirmState(@Param("id") String id) {
        List<OrderAllot> l =
                listOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getId, id));
        if (l.isEmpty()) {
            return null;
        }
        OrderAllot oa = l.get(0);
        return rowMap(
                "isVdConfirm", oa.getIsVdConfirm() == null ? 0 : (oa.getIsVdConfirm() ? 1 : 0),
                "vdConfirmUser", oa.getVdConfirmUser(),
                "vdConfirmDate", oa.getVdConfirmDate());
    }

    // ==================== 成品入库预约 ====================

    default long countReserveStorages(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        return inBatches(
                        nums,
                        500,
                        chunk -> listOf(
                                ReserveStorageHeader.class,
                                Wrappers.<ReserveStorageHeader>lambdaQuery()
                                        .in(ReserveStorageHeader::getRelOrderNum, chunk)
                                        .and(!isBlank(orderNum), w -> w.like(
                                                        ReserveStorageHeader::getOrderNum, orderNum)
                                                .or()
                                                .like(ReserveStorageHeader::getRelOrderNum, orderNum))))
                .size();
    }

    default List<Map<String, Object>> selectReserveStorages(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return new ArrayList<>();
        }
        List<ReserveStorageHeader> heads = inBatches(
                nums,
                500,
                chunk -> listOf(
                        ReserveStorageHeader.class,
                        Wrappers.<ReserveStorageHeader>lambdaQuery().in(ReserveStorageHeader::getRelOrderNum, chunk)));
        Map<String, ReserveStorageHeader> uniq = new LinkedHashMap<>();
        for (ReserveStorageHeader h : heads) {
            uniq.putIfAbsent(h.getHeadId(), h);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (ReserveStorageHeader h : uniq.values()) {
            if (!isBlank(orderNum)
                    && !(nvl(h.getOrderNum()).contains(orderNum)
                            || nvl(h.getRelOrderNum()).contains(orderNum))) {
                continue;
            }
            out.add(rowMap(
                    "headId", h.getHeadId(),
                    "orderNum", h.getOrderNum(),
                    "relOrderNum", h.getRelOrderNum(),
                    "remark", h.getRemark(),
                    "qualityCheckRemark", h.getQualityCheckRemark(),
                    "createDate", h.getCreateDate(),
                    "createBy", h.getCreateBy()));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "createDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    default long countPoHeaderDone(@Param("orderNum") String orderNum) {
        return TableQuery.count(
                "PO_ProductHeader", W.of().eq("OrderNum", orderNum).eq("OrderStatus", 2));
    }

    default List<Map<String, Object>> selectWarehouseById(@Param("id") String id) {
        return TableQuery.select("WarehouseName, IsEnabled", "MTR_Warehouse", W.of().eq("Id", id));
    }

    @Insert(
            """
            INSERT INTO PDC_ReserveStorageHeader (HeadId, OrderNum, RelOrderNum, Remark, CreateDate)
            VALUES (#{headId}, #{orderNum}, #{relOrderNum}, #{remark}, NOW())
            """)
    int insertReserveStorageHeader(
            @Param("headId") String headId,
            @Param("orderNum") String orderNum,
            @Param("relOrderNum") String relOrderNum,
            @Param("remark") String remark);

    // ==================== 延期申请 ====================

    default long countDelayApplies(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        return inBatches(
                        nums,
                        500,
                        chunk -> listOf(
                                DelayApplyHeader.class,
                                Wrappers.<DelayApplyHeader>lambdaQuery()
                                        .in(DelayApplyHeader::getRelOrderNum, chunk)
                                        .and(!isBlank(orderNum), w -> w.like(DelayApplyHeader::getOrderNum, orderNum)
                                                .or()
                                                .like(DelayApplyHeader::getRelOrderNum, orderNum))))
                .size();
    }

    default List<Map<String, Object>> selectDelayApplies(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return new ArrayList<>();
        }
        List<DelayApplyHeader> heads = inBatches(
                nums,
                500,
                chunk -> listOf(
                        DelayApplyHeader.class,
                        Wrappers.<DelayApplyHeader>lambdaQuery().in(DelayApplyHeader::getRelOrderNum, chunk)));
        Map<String, DelayApplyHeader> uniq = new LinkedHashMap<>();
        for (DelayApplyHeader h : heads) {
            uniq.putIfAbsent(h.getHeadId(), h);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (DelayApplyHeader h : uniq.values()) {
            if (!isBlank(orderNum)
                    && !(nvl(h.getOrderNum()).contains(orderNum)
                            || nvl(h.getRelOrderNum()).contains(orderNum))) {
                continue;
            }
            out.add(rowMap(
                    "headId", h.getHeadId(),
                    "orderNum", h.getOrderNum(),
                    "category", h.getCategory(),
                    "relOrderNum", h.getRelOrderNum(),
                    "dutyDept", h.getDutyDept(),
                    "dutyUser", h.getDutyUser(),
                    "auditStatus", h.getAuditStatus(),
                    "remark", h.getRemark(),
                    "createDate", h.getCreateDate()));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "createDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    @Insert(
            """
            INSERT INTO PDC_DelayApplyHeader
              (HeadId, OrderNum, Category, RelOrderNum, DutyDept, DutyUser, AuditStatus, Remark, CreateDate)
            VALUES (#{headId}, #{orderNum}, '延期申请', #{relOrderNum}, #{dutyDept}, #{dutyUser}, 0, #{remark}, NOW())
            """)
    int insertDelayApplyHeader(
            @Param("headId") String headId,
            @Param("orderNum") String orderNum,
            @Param("relOrderNum") String relOrderNum,
            @Param("dutyDept") String dutyDept,
            @Param("dutyUser") String dutyUser,
            @Param("remark") String remark);

    // ==================== 加价申请 ====================

    default long countMarkupApplies(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        List<MarkupApplyLine> lines = inBatches(
                nums,
                500,
                chunk -> listOf(
                        MarkupApplyLine.class,
                        Wrappers.<MarkupApplyLine>lambdaQuery().in(MarkupApplyLine::getOrderNum, chunk)));
        return lines.stream()
                .filter(l -> isBlank(orderNum) || nvl(l.getOrderNum()).contains(orderNum))
                .map(MarkupApplyLine::getOrderNum)
                .distinct()
                .count();
    }

    default List<Map<String, Object>> selectMarkupApplies(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return new ArrayList<>();
        }
        List<MarkupApplyLine> all = inBatches(
                nums,
                500,
                chunk -> listOf(
                        MarkupApplyLine.class,
                        Wrappers.<MarkupApplyLine>lambdaQuery().in(MarkupApplyLine::getOrderNum, chunk)));
        // 原 SQL：JOIN PDC_OrderAllot ON oa.OrderNum = l.OrderNum WHERE oa.VdId = #{vdId}
        // 若同一制单号存在多条分配记录（同 VdId），原 JOIN 会按分配行数展开；这里按分配行数展开以保持结果一致
        List<OrderAllot> allocs =
                listOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getVdId, vdId));
        Map<String, Long> allocCnt = allocs.stream()
                .filter(a -> a.getOrderNum() != null)
                .collect(Collectors.groupingBy(OrderAllot::getOrderNum, Collectors.counting()));
        List<MarkupApplyLine> lines = all.stream()
                .filter(l -> isBlank(orderNum) || nvl(l.getOrderNum()).contains(orderNum))
                .toList();
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, MarkupApplyHeader> headers = indexByLast(
                inBatches(
                        colSet(lines, MarkupApplyLine::getHeadId),
                        500,
                        chunk -> listOf(
                                MarkupApplyHeader.class,
                                Wrappers.<MarkupApplyHeader>lambdaQuery().in(MarkupApplyHeader::getHeadId, chunk))),
                MarkupApplyHeader::getHeadId,
                h -> h);
        List<Map<String, Object>> out = new ArrayList<>();
        for (MarkupApplyLine l : lines) {
            MarkupApplyHeader h = headers.get(l.getHeadId());
            if (h == null) {
                continue;
            }
            int repeat = (int) Math.max(1L, allocCnt.getOrDefault(l.getOrderNum(), 1L));
            for (int r = 0; r < repeat; r++) {
                out.add(rowMap(
                        "headId", l.getHeadId(),
                        "orderNum", l.getOrderNum(),
                        "orderCatagory", l.getOrderCatagory(),
                        "vdShortName", l.getVdShortName(),
                        "oldPrice", l.getOldPrice(),
                        "newPrice", l.getNewPrice(),
                        "markupReason", l.getMarkupReason(),
                        "isPermanentPrice", l.getIsPermanentPrice(),
                        "createDate", h.getCreateDate()));
            }
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "createDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    default List<Map<String, Object>> selectProductLineWithOrder(@Param("lineId") String lineId) {
        List<Map<String, Object>> lines = productLinesByIds(List.of(lineId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> pl = lines.get(0);
        List<Map<String, Object>> headRows = TableQuery.select(
                "HeadId, OrderNum, OrderStatus", "PO_ProductHeader", W.of().eq("HeadId", gs(pl, "HeadId")));
        if (headRows.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> h = headRows.get(0);
        return List.of(rowMap(
                "lineId", g(pl, "LineId"),
                "orderNum", g(h, "OrderNum"),
                "headId", g(h, "HeadId"),
                "orderStatus", g(h, "OrderStatus")));
    }

    default long countStorageOrderLineByLineId(@Param("lineId") String lineId) {
        return countOf(
                StorageOrderLine.class,
                Wrappers.<StorageOrderLine>lambdaQuery().eq(StorageOrderLine::getPoProductLineId, lineId));
    }

    default long countMarkupApplyHeaderByLineId(@Param("lineId") String lineId) {
        return countOf(
                MarkupApplyHeader.class,
                Wrappers.<MarkupApplyHeader>lambdaQuery().eq(MarkupApplyHeader::getPoProductLineId, lineId));
    }

    @Insert(
            """
            INSERT INTO PDC_MarkupApplyHeader (HeadId, PoProductLineId, Remark, CreateDate)
            VALUES (#{headId}, #{lineId}, #{remark}, NOW())
            """)
    int insertMarkupApplyHeader(
            @Param("headId") String headId, @Param("lineId") String lineId, @Param("remark") String remark);

    // ==================== 物料领用 ====================

    default long countTakeMtrsByVd(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        W w = W.of().eq("VdId", vdId);
        if (!isBlank(orderNum)) {
            w.orLike("OrderNum", "RelOrderNum", orderNum);
        }
        return TableQuery.count("MTR_TakeMtrHeader", w);
    }

    default List<Map<String, Object>> selectTakeMtrsByVd(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        W w = W.of().eq("VdId", vdId);
        if (!isBlank(orderNum)) {
            w.orLike("OrderNum", "RelOrderNum", orderNum);
        }
        List<Map<String, Object>> rows = TableQuery.select(
                "HeadId, OrderNum, OrderCatagory, RelOrderNum, ItemSpu, TakeUser, TakeCatagory, Remark, CreateDate",
                "MTR_TakeMtrHeader",
                w);
        rows.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "CreateDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : slice(rows, limit, offset)) {
            out.add(rowMap(
                    "headId", g(r, "HeadId"),
                    "orderNum", g(r, "OrderNum"),
                    "orderCatagory", g(r, "OrderCatagory"),
                    "relOrderNum", g(r, "RelOrderNum"),
                    "itemSpu", g(r, "ItemSpu"),
                    "takeUser", g(r, "TakeUser"),
                    "takeCatagory", g(r, "TakeCatagory"),
                    "remark", g(r, "Remark"),
                    "createDate", g(r, "CreateDate")));
        }
        return out;
    }

    default long countSkcOrDesignByItemSpu(@Param("itemSpu") String itemSpu) {
        return TableQuery.count("DS_ItemSkc", W.of().eq("ItemSpu", itemSpu))
                + TableQuery.count("DS_Design", W.of().eq("DesignCode", itemSpu));
    }

    @Insert(
            """
            INSERT INTO MTR_TakeMtrHeader
              (HeadId, VdId, OrderNum, OrderCatagory, RelOrderNum, ItemSpu, TakeUser, TakeCatagory, Remark, CreateDate)
            VALUES (#{headId}, #{vdId}, #{orderNum}, #{orderCatagory}, #{relOrderNum}, #{itemSpu},
                    #{takeUser}, #{takeCatagory}, #{remark}, NOW())
            """)
    int insertTakeMtrHeader(
            @Param("headId") String headId,
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("orderCatagory") String orderCatagory,
            @Param("relOrderNum") String relOrderNum,
            @Param("itemSpu") String itemSpu,
            @Param("takeUser") String takeUser,
            @Param("takeCatagory") String takeCatagory,
            @Param("remark") String remark);

    // ==================== 报表定义读取 ====================

    default List<Map<String, Object>> selectRptDefinitionByCode(@Param("defCode") String defCode) {
        return TableQuery.select(
                "SqlText, ParamSchema, ColumnSchema, DefaultSort",
                "Rpt_Definition",
                W.of().eq("DefCode", defCode).eq("Enabled", 1));
    }

    default List<Map<String, Object>> selectRptDefinitionSql(@Param("defCode") String defCode) {
        return TableQuery.select(
                "SqlText", "Rpt_Definition", W.of().eq("DefCode", defCode).eq("Enabled", 1));
    }

    // 门户报表（count/page/export）的受控动态 SQL 不再走 Mapper 注解，改由
    // VdPortalController 经 PortalReportSql 执行（SQL 仅来自 Rpt_Definition.SqlText 白名单）。

    // ==================== 样衣协同 ====================

    record SampleKind(String key, String table) {}

    SampleKind SK_CUT = new SampleKind("cut", "DS_SampleCut");
    SampleKind SK_PAPER = new SampleKind("paper", "DS_SamplePaper");
    SampleKind SK_TAILOR = new SampleKind("tailor", "DS_SampleTailor");
    SampleKind SK_SEC = new SampleKind("sec-process", "DS_SampleSecProcess");

    static SampleKind sampleKindOf(String kind) {
        return switch (kind == null ? "" : kind) {
            case "cut" -> SK_CUT;
            case "paper" -> SK_PAPER;
            case "sec-process" -> SK_SEC;
            default -> SK_TAILOR;
        };
    }

    /** 样衣任务列表/计数共用的前置数据 */
    record SampleTaskBase(
            List<Map<String, Object>> orders,
            Map<String, Map<String, Object>> designs,
            Map<String, Map<String, Object>> vendors,
            Map<String, Map<String, Object>> colors,
            List<Map<String, Object>> processes) {}

    String SAMPLE_PROC_COLS =
            "Id, SampleOrderId, ComleteStatus, MtrCompleteDate, DosingCompleteDate, DosingUser, CutUser, CutNum, "
                    + "DelayReason, CutCompleteDate, CutRemark, ReceiveLayoutDate, PaperUser, PaperCategory, PaperNum, "
                    + "PaparCoefficient, CompleteDate, PaperRemark, ReceiveEmbroiderDate, TailorDate, TailorUser, "
                    + "CompleteNum, TailorUnitPrice, ToCostDate, ToDesignDate, TailorRemark, ReceiveDraftDesignDate, "
                    + "Merchandiser, ProcessVdId, ProcessVdId2, ProcessPrice, ProcessPrice2, ProcessCategory, SendDate, "
                    + "SendDate2, TakeBackdDate, TakeBackdDate2, MerchandiserPrice, MerchandiserPrice2, ProcessRemark, "
                    + "SetCompleteBy";

    private static SampleTaskBase loadSampleBase(String kind, String vdId, String keyword) {
        List<Map<String, Object>> orders = TableQuery.select(
                "Id, OrderNum, Status, Category, DevelopType, DevelopVdId, DsId, ColorId, CreateDate",
                "DS_SampleOrder",
                W.of().eq("DevelopVdId", vdId).eq("DevelopType", "外部开发"));
        if (orders.isEmpty()) {
            return new SampleTaskBase(orders, Map.of(), Map.of(), Map.of(), List.of());
        }
        Map<String, Map<String, Object>> designs = indexByLast(
                inBatches(
                        colSet(orders, o -> gs(o, "DsId")),
                        500,
                        chunk -> TableQuery.select(
                                "Id, DesignCode, DesignYear, DesignSeason, BrandCode, ItemSpu, StyleType1",
                                "DS_Design",
                                W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
        if (!isBlank(keyword)) {
            orders = orders.stream()
                    .filter(o -> {
                        Map<String, Object> d = designs.get(gs(o, "DsId"));
                        return nvl(gs(o, "OrderNum")).contains(keyword)
                                || (d != null
                                        && (nvl(gs(d, "DesignCode")).contains(keyword)
                                                || nvl(gs(d, "ItemSpu")).contains(keyword)));
                    })
                    .toList();
            if (orders.isEmpty()) {
                return new SampleTaskBase(orders, Map.of(), Map.of(), Map.of(), List.of());
            }
        }
        Map<String, Map<String, Object>> vendors = vendorMap(colSet(orders, o -> gs(o, "DevelopVdId")));
        Map<String, Map<String, Object>> colors = colorMap(colSet(orders, o -> gs(o, "ColorId")));
        SampleKind sk = sampleKindOf(kind);
        List<Map<String, Object>> procs = TableQuery.select(
                SAMPLE_PROC_COLS, sk.table(), W.of().in("SampleOrderId", colSet(orders, o -> gs(o, "Id"))));
        return new SampleTaskBase(orders, designs, vendors, colors, procs);
    }

    default long countSampleTasks(
            @Param("kind") String kind, @Param("vdId") String vdId, @Param("keyword") String keyword) {
        SampleTaskBase base = loadSampleBase(kind, vdId, keyword);
        if (base.orders().isEmpty()) {
            return 0;
        }
        Map<String, Long> byOrder = base.processes().stream()
                .collect(Collectors.groupingBy(p -> nvl(gs(p, "SampleOrderId")), Collectors.counting()));
        long cnt = 0;
        for (Map<String, Object> o : base.orders()) {
            cnt += Math.max(1L, byOrder.getOrDefault(gs(o, "Id"), 0L));
        }
        return cnt;
    }

    default List<Map<String, Object>> selectSampleTasks(
            @Param("kind") String kind,
            @Param("vdId") String vdId,
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        SampleTaskBase base = loadSampleBase(kind, vdId, keyword);
        if (base.orders().isEmpty()) {
            return new ArrayList<>();
        }
        SampleKind sk = sampleKindOf(kind);
        Map<String, List<Map<String, Object>>> byOrder =
                base.processes().stream().collect(Collectors.groupingBy(p -> nvl(gs(p, "SampleOrderId"))));
        Map<String, Map<String, Object>> types = indexByLast(
                inBatches(
                        colSet(base.designs().values(), d -> gs(d, "StyleType1")),
                        500,
                        chunk -> TableQuery.select("Id, Name", "BASE_StyleType", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
        Map<String, Map<String, Object>> orgs = indexByLast(
                inBatches(
                        colSet(base.designs().values(), d -> gs(d, "BrandCode")),
                        500,
                        chunk -> TableQuery.select(
                                "OrganizationCode, OrganizationName",
                                "SYS_Organization",
                                W.of().in("OrganizationCode", chunk))),
                r -> gs(r, "OrganizationCode"),
                r -> r);
        List<Map<String, Object>> sorted = new ArrayList<>(base.orders());
        sorted.sort(Comparator.comparing(
                (Map<String, Object> o) -> dt(g(o, "CreateDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> so : sorted) {
            Map<String, Object> ds = base.designs().get(gs(so, "DsId"));
            Map<String, Object> vd = base.vendors().get(gs(so, "DevelopVdId"));
            Map<String, Object> c = base.colors().get(gs(so, "ColorId"));
            Map<String, Object> st = ds == null ? null : types.get(gs(ds, "StyleType1"));
            Map<String, Object> org = ds == null ? null : orgs.get(gs(ds, "BrandCode"));
            List<Map<String, Object>> procs = byOrder.get(gs(so, "Id"));
            if (procs == null || procs.isEmpty()) {
                procs = Collections.singletonList(null);
            }
            for (Map<String, Object> x : procs) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("sampleOrderId", g(so, "Id"));
                r.put("orderNum", g(so, "OrderNum"));
                r.put("status", g(so, "Status"));
                r.put("category", g(so, "Category"));
                r.put("developType", g(so, "DevelopType"));
                r.put("vdId", g(so, "DevelopVdId"));
                r.put("vdShortName", vd == null ? null : g(vd, "VdShortName"));
                r.put("designCode", ds == null ? null : g(ds, "DesignCode"));
                r.put("designYear", ds == null ? null : g(ds, "DesignYear"));
                r.put("designSeason", ds == null ? null : g(ds, "DesignSeason"));
                r.put("brandCode", ds == null ? null : g(ds, "BrandCode"));
                r.put("organizationName", org == null ? null : g(org, "OrganizationName"));
                r.put("itemSpu", ds == null ? null : g(ds, "ItemSpu"));
                r.put("styleTypeName3", st == null ? null : g(st, "Name"));
                r.put("colorName", c == null ? null : cat(g(c, "Name"), "(", g(c, "Code")) + ")");
                Object status = x == null ? 0 : nz(i(g(x, "ComleteStatus")));
                switch (sk.key()) {
                    case "cut" -> {
                        r.put("sampleCutId", x == null ? null : g(x, "Id"));
                        r.put("mtrCompleteDate", x == null ? null : g(x, "MtrCompleteDate"));
                        r.put("dosingCompleteDate", x == null ? null : g(x, "DosingCompleteDate"));
                        r.put("dosingUser", x == null ? null : g(x, "DosingUser"));
                        r.put("cutUser", x == null ? null : g(x, "CutUser"));
                        r.put("cutNum", x == null ? null : g(x, "CutNum"));
                        r.put("delayReason", x == null ? null : g(x, "DelayReason"));
                        r.put("cutCompleteDate", x == null ? null : g(x, "CutCompleteDate"));
                        r.put("cutRemark", x == null ? null : g(x, "CutRemark"));
                        r.put("comleteStatus", status);
                    }
                    case "paper" -> {
                        r.put("samplePaperId", x == null ? null : g(x, "Id"));
                        r.put("receiveLayoutDate", x == null ? null : g(x, "ReceiveLayoutDate"));
                        r.put("paperUser", x == null ? null : g(x, "PaperUser"));
                        r.put("paperCategory", x == null ? null : g(x, "PaperCategory"));
                        r.put("paperNum", x == null ? null : g(x, "PaperNum"));
                        r.put("paparCoefficient", x == null ? null : g(x, "PaparCoefficient"));
                        r.put("completeDate", x == null ? null : g(x, "CompleteDate"));
                        r.put("paperRemark", x == null ? null : g(x, "PaperRemark"));
                        r.put("comleteStatus", status);
                    }
                    case "tailor" -> {
                        r.put("sampleTailorId", x == null ? null : g(x, "Id"));
                        r.put("receiveEmbroiderDate", x == null ? null : g(x, "ReceiveEmbroiderDate"));
                        r.put("tailorDate", x == null ? null : g(x, "TailorDate"));
                        r.put("tailorUser", x == null ? null : g(x, "TailorUser"));
                        r.put("completeNum", x == null ? null : g(x, "CompleteNum"));
                        r.put("tailorUnitPrice", x == null ? null : g(x, "TailorUnitPrice"));
                        r.put("toCostDate", x == null ? null : g(x, "ToCostDate"));
                        r.put("toDesignDate", x == null ? null : g(x, "ToDesignDate"));
                        r.put("completeDate", x == null ? null : g(x, "CompleteDate"));
                        r.put("tailorRemark", x == null ? null : g(x, "TailorRemark"));
                        r.put("comleteStatus", status);
                    }
                    default -> {
                        r.put("sampleSecProcessId", x == null ? null : g(x, "Id"));
                        r.put("receiveDraftDesignDate", x == null ? null : g(x, "ReceiveDraftDesignDate"));
                        r.put("merchandiser", x == null ? null : g(x, "Merchandiser"));
                        r.put("processVdId", x == null ? null : g(x, "ProcessVdId"));
                        r.put("processVdId2", x == null ? null : g(x, "ProcessVdId2"));
                        r.put("processPrice", x == null ? null : g(x, "ProcessPrice"));
                        r.put("processPrice2", x == null ? null : g(x, "ProcessPrice2"));
                        r.put("processCategory", x == null ? null : g(x, "ProcessCategory"));
                        r.put("sendDate", x == null ? null : g(x, "SendDate"));
                        r.put("sendDate2", x == null ? null : g(x, "SendDate2"));
                        r.put("takeBackdDate", x == null ? null : g(x, "TakeBackdDate"));
                        r.put("takeBackdDate2", x == null ? null : g(x, "TakeBackdDate2"));
                        r.put("merchandiserPrice", x == null ? null : g(x, "MerchandiserPrice"));
                        r.put("merchandiserPrice2", x == null ? null : g(x, "MerchandiserPrice2"));
                        r.put("completeDate", x == null ? null : g(x, "CompleteDate"));
                        r.put("processRemark", x == null ? null : g(x, "ProcessRemark"));
                        r.put("comleteStatus", status);
                    }
                }
                out.add(r);
            }
        }
        return slice(out, limit, offset);
    }

    default long countSampleTaskByOrder(@Param("kind") String kind, @Param("sampleOrderId") String sampleOrderId) {
        SampleKind sk = kind == null ? SK_CUT : sampleKindOf(kind);
        return TableQuery.count(sk.table(), W.of().eq("SampleOrderId", sampleOrderId));
    }

    @Insert(
            """
            INSERT INTO DS_SamplePaper (Id, SampleOrderId, ReceiveLayoutDate, PaperUser, PaperCategory,
                PaperNum, PaparCoefficient, PaperRemark, ComleteStatus, CreateBy, CreateDate)
            VALUES (#{id}, #{sampleOrderId}, #{receiveLayoutDate}, #{paperUser}, #{paperCategory},
                #{paperNum}, #{paparCoefficient}, #{paperRemark}, 0, #{createBy}, NOW())
            """)
    int insertSamplePaper(
            @Param("id") String id,
            @Param("sampleOrderId") String sampleOrderId,
            @Param("receiveLayoutDate") LocalDateTime receiveLayoutDate,
            @Param("paperUser") String paperUser,
            @Param("paperCategory") String paperCategory,
            @Param("paperNum") Integer paperNum,
            @Param("paparCoefficient") Double paparCoefficient,
            @Param("paperRemark") String paperRemark,
            @Param("createBy") String createBy);

    @Insert(
            """
            INSERT INTO DS_SampleTailor (Id, SampleOrderId, ReceiveEmbroiderDate, TailorDate, TailorUser,
                CompleteNum, TailorUnitPrice, ToCostDate, ToDesignDate, TailorRemark, ComleteStatus, CreateBy, CreateDate)
            VALUES (#{id}, #{sampleOrderId}, #{receiveEmbroiderDate}, #{tailorDate}, #{tailorUser},
                #{completeNum}, #{tailorUnitPrice}, #{toCostDate}, #{toDesignDate}, #{tailorRemark}, 0, #{createBy}, NOW())
            """)
    int insertSampleTailor(
            @Param("id") String id,
            @Param("sampleOrderId") String sampleOrderId,
            @Param("receiveEmbroiderDate") LocalDateTime receiveEmbroiderDate,
            @Param("tailorDate") LocalDateTime tailorDate,
            @Param("tailorUser") String tailorUser,
            @Param("completeNum") Integer completeNum,
            @Param("tailorUnitPrice") Double tailorUnitPrice,
            @Param("toCostDate") LocalDateTime toCostDate,
            @Param("toDesignDate") LocalDateTime toDesignDate,
            @Param("tailorRemark") String tailorRemark,
            @Param("createBy") String createBy);

    @Insert(
            """
            INSERT INTO DS_SampleSecProcess (Id, SampleOrderId, ReceiveDraftDesignDate, Merchandiser,
                ProcessVdId, ProcessVdId2, ProcessPrice, ProcessPrice2, ProcessCategory,
                SendDate, SendDate2, TakeBackdDate, TakeBackdDate2, MerchandiserPrice, MerchandiserPrice2,
                ProcessRemark, ComleteStatus, CreateBy, CreateDate)
            VALUES (#{id}, #{sampleOrderId}, #{receiveDraftDesignDate}, #{merchandiser},
                #{processVdId}, #{processVdId2}, #{processPrice}, #{processPrice2}, #{processCategory},
                #{sendDate}, #{sendDate2}, #{takeBackdDate}, #{takeBackdDate2},
                #{merchandiserPrice}, #{merchandiserPrice2},
                #{processRemark}, 0, #{createBy}, NOW())
            """)
    int insertSampleSecProcess(
            @Param("id") String id,
            @Param("sampleOrderId") String sampleOrderId,
            @Param("receiveDraftDesignDate") LocalDateTime receiveDraftDesignDate,
            @Param("merchandiser") String merchandiser,
            @Param("processVdId") String processVdId,
            @Param("processVdId2") String processVdId2,
            @Param("processPrice") Double processPrice,
            @Param("processPrice2") Double processPrice2,
            @Param("processCategory") String processCategory,
            @Param("sendDate") LocalDateTime sendDate,
            @Param("sendDate2") LocalDateTime sendDate2,
            @Param("takeBackdDate") LocalDateTime takeBackdDate,
            @Param("takeBackdDate2") LocalDateTime takeBackdDate2,
            @Param("merchandiserPrice") Double merchandiserPrice,
            @Param("merchandiserPrice2") Double merchandiserPrice2,
            @Param("processRemark") String processRemark,
            @Param("createBy") String createBy);

    @Insert(
            """
            INSERT INTO DS_SampleCut (Id, SampleOrderId, MtrCompleteDate, DosingCompleteDate, DosingUser,
                CutUser, CutNum, DelayReason, CutRemark, ComleteStatus, CreateBy, CreateDate)
            VALUES (#{id}, #{sampleOrderId}, #{mtrCompleteDate}, #{dosingCompleteDate}, #{dosingUser},
                #{cutUser}, #{cutNum}, #{delayReason}, #{cutRemark}, 0, #{createBy}, NOW())
            """)
    int insertSampleCut(
            @Param("id") String id,
            @Param("sampleOrderId") String sampleOrderId,
            @Param("mtrCompleteDate") LocalDateTime mtrCompleteDate,
            @Param("dosingCompleteDate") LocalDateTime dosingCompleteDate,
            @Param("dosingUser") String dosingUser,
            @Param("cutUser") String cutUser,
            @Param("cutNum") Integer cutNum,
            @Param("delayReason") String delayReason,
            @Param("cutRemark") String cutRemark,
            @Param("createBy") String createBy);

    @Update(
            """
            UPDATE DS_SamplePaper SET ReceiveLayoutDate = #{receiveLayoutDate}, PaperUser = #{paperUser},
              PaperCategory = #{paperCategory}, PaperNum = #{paperNum}, PaparCoefficient = #{paparCoefficient},
              PaperRemark = #{paperRemark}, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateSamplePaper(
            @Param("id") String id,
            @Param("receiveLayoutDate") LocalDateTime receiveLayoutDate,
            @Param("paperUser") String paperUser,
            @Param("paperCategory") String paperCategory,
            @Param("paperNum") Integer paperNum,
            @Param("paparCoefficient") Double paparCoefficient,
            @Param("paperRemark") String paperRemark,
            @Param("modifyBy") String modifyBy);

    @Update(
            """
            UPDATE DS_SampleTailor SET ReceiveEmbroiderDate = #{receiveEmbroiderDate}, TailorDate = #{tailorDate},
              TailorUser = #{tailorUser}, CompleteNum = #{completeNum}, TailorUnitPrice = #{tailorUnitPrice},
              ToCostDate = #{toCostDate}, ToDesignDate = #{toDesignDate}, TailorRemark = #{tailorRemark},
              ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateSampleTailor(
            @Param("id") String id,
            @Param("receiveEmbroiderDate") LocalDateTime receiveEmbroiderDate,
            @Param("tailorDate") LocalDateTime tailorDate,
            @Param("tailorUser") String tailorUser,
            @Param("completeNum") Integer completeNum,
            @Param("tailorUnitPrice") Double tailorUnitPrice,
            @Param("toCostDate") LocalDateTime toCostDate,
            @Param("toDesignDate") LocalDateTime toDesignDate,
            @Param("tailorRemark") String tailorRemark,
            @Param("modifyBy") String modifyBy);

    @Update(
            """
            UPDATE DS_SampleSecProcess SET ReceiveDraftDesignDate = #{receiveDraftDesignDate},
              Merchandiser = #{merchandiser}, ProcessVdId = #{processVdId}, ProcessVdId2 = #{processVdId2},
              ProcessPrice = #{processPrice}, ProcessPrice2 = #{processPrice2}, ProcessCategory = #{processCategory},
              SendDate = #{sendDate}, SendDate2 = #{sendDate2}, TakeBackdDate = #{takeBackdDate},
              TakeBackdDate2 = #{takeBackdDate2}, MerchandiserPrice = #{merchandiserPrice},
              MerchandiserPrice2 = #{merchandiserPrice2}, ProcessRemark = #{processRemark},
              ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateSampleSecProcess(
            @Param("id") String id,
            @Param("receiveDraftDesignDate") LocalDateTime receiveDraftDesignDate,
            @Param("merchandiser") String merchandiser,
            @Param("processVdId") String processVdId,
            @Param("processVdId2") String processVdId2,
            @Param("processPrice") Double processPrice,
            @Param("processPrice2") Double processPrice2,
            @Param("processCategory") String processCategory,
            @Param("sendDate") LocalDateTime sendDate,
            @Param("sendDate2") LocalDateTime sendDate2,
            @Param("takeBackdDate") LocalDateTime takeBackdDate,
            @Param("takeBackdDate2") LocalDateTime takeBackdDate2,
            @Param("merchandiserPrice") Double merchandiserPrice,
            @Param("merchandiserPrice2") Double merchandiserPrice2,
            @Param("processRemark") String processRemark,
            @Param("modifyBy") String modifyBy);

    @Update(
            """
            UPDATE DS_SampleSecProcess SET ReceiveDraftDesignDate = #{receiveDraftDesignDate},
              Merchandiser = #{merchandiser}, ProcessVdId = #{processVdId}, ProcessVdId2 = #{processVdId2},
              ProcessPrice = #{processPrice}, ProcessPrice2 = #{processPrice2}, ProcessCategory = #{processCategory},
              SendDate = #{sendDate}, SendDate2 = #{sendDate2}, TakeBackdDate = #{takeBackdDate},
              TakeBackdDate2 = #{takeBackdDate2}, MerchandiserPrice = #{merchandiserPrice},
              MerchandiserPrice2 = #{merchandiserPrice2}, ProcessRemark = #{processRemark},
              ComleteStatus = '1', CompleteDate = NOW(), SetCompleteDate = NOW(), SetCompleteBy = #{setCompleteBy},
              ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateSampleSecProcessAndFinish(
            @Param("id") String id,
            @Param("receiveDraftDesignDate") LocalDateTime receiveDraftDesignDate,
            @Param("merchandiser") String merchandiser,
            @Param("processVdId") String processVdId,
            @Param("processVdId2") String processVdId2,
            @Param("processPrice") Double processPrice,
            @Param("processPrice2") Double processPrice2,
            @Param("processCategory") String processCategory,
            @Param("sendDate") LocalDateTime sendDate,
            @Param("sendDate2") LocalDateTime sendDate2,
            @Param("takeBackdDate") LocalDateTime takeBackdDate,
            @Param("takeBackdDate2") LocalDateTime takeBackdDate2,
            @Param("merchandiserPrice") Double merchandiserPrice,
            @Param("merchandiserPrice2") Double merchandiserPrice2,
            @Param("processRemark") String processRemark,
            @Param("setCompleteBy") String setCompleteBy,
            @Param("modifyBy") String modifyBy);

    @Update(
            """
            UPDATE DS_SampleCut SET MtrCompleteDate = #{mtrCompleteDate}, DosingCompleteDate = #{dosingCompleteDate},
              DosingUser = #{dosingUser}, CutUser = #{cutUser}, CutNum = #{cutNum},
              DelayReason = #{delayReason}, CutRemark = #{cutRemark},
              ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateSampleCut(
            @Param("id") String id,
            @Param("mtrCompleteDate") LocalDateTime mtrCompleteDate,
            @Param("dosingCompleteDate") LocalDateTime dosingCompleteDate,
            @Param("dosingUser") String dosingUser,
            @Param("cutUser") String cutUser,
            @Param("cutNum") Integer cutNum,
            @Param("delayReason") String delayReason,
            @Param("cutRemark") String cutRemark,
            @Param("modifyBy") String modifyBy);

    @Update("UPDATE DS_SamplePaper SET ComleteStatus = 1, CompleteDate = NOW(), CreateBy = #{user} WHERE Id = #{id}")
    int completeSamplePaper(@Param("user") String user, @Param("id") String id);

    @Update("UPDATE DS_SampleTailor SET ComleteStatus = 1, CompleteDate = NOW(), CreateBy = #{user} WHERE Id = #{id}")
    int completeSampleTailor(@Param("user") String user, @Param("id") String id);

    @Update(
            """
            UPDATE DS_SampleSecProcess SET ComleteStatus = '1', CompleteDate = NOW(),
              SetCompleteDate = NOW(), SetCompleteBy = #{user} WHERE Id = #{id}
            """)
    int completeSampleSecProcess(@Param("user") String user, @Param("id") String id);

    @Update("UPDATE DS_SampleCut SET ComleteStatus = '1', CutCompleteDate = NOW(), CreateBy = #{user} WHERE Id = #{id}")
    int completeSampleCut(@Param("user") String user, @Param("id") String id);

    default Map<String, Object> selectSampleCutState(@Param("id") String id) {
        List<Map<String, Object>> r = TableQuery.select(
                "ComleteStatus AS comleteStatus, CutCompleteDate AS completeDate", "DS_SampleCut", W.of().eq("Id", id));
        return r.isEmpty() ? null : r.get(0);
    }

    default Map<String, Object> selectSamplePaperState(@Param("id") String id) {
        List<Map<String, Object>> r = TableQuery.select(
                "ComleteStatus AS comleteStatus, CompleteDate AS completeDate", "DS_SamplePaper", W.of().eq("Id", id));
        return r.isEmpty() ? null : r.get(0);
    }

    default Map<String, Object> selectSampleSecProcessState(@Param("id") String id) {
        List<Map<String, Object>> r = TableQuery.select(
                "ComleteStatus AS comleteStatus, CompleteDate AS completeDate",
                "DS_SampleSecProcess",
                W.of().eq("Id", id));
        return r.isEmpty() ? null : r.get(0);
    }

    default Map<String, Object> selectSampleTailorState(@Param("id") String id) {
        List<Map<String, Object>> r = TableQuery.select(
                "ComleteStatus AS comleteStatus, CompleteDate AS completeDate", "DS_SampleTailor", W.of().eq("Id", id));
        return r.isEmpty() ? null : r.get(0);
    }

    @Delete("DELETE FROM DS_SampleSecProcess WHERE Id = #{id}")
    int deleteSampleSecProcess(@Param("id") String id);

    default List<Map<String, Object>> selectSampleOrderById(@Param("id") String id) {
        return TableQuery.select("Id, DevelopVdId, DevelopType", "DS_SampleOrder", W.of().eq("Id", id));
    }

    default List<Map<String, Object>> selectSampleProcessRow(@Param("kind") String kind, @Param("id") String id) {
        SampleKind sk = sampleKindOf(kind);
        List<Map<String, Object>> xs =
                TableQuery.select("Id, SampleOrderId, ComleteStatus", sk.table(), W.of().eq("Id", id));
        if (xs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> x = xs.get(0);
        List<Map<String, Object>> sos =
                TableQuery.select("Id, DevelopVdId", "DS_SampleOrder", W.of().eq("Id", gs(x, "SampleOrderId")));
        if (sos.isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(rowMap(
                "id", g(x, "Id"),
                "sampleOrderId", g(x, "SampleOrderId"),
                "comleteStatus", g(x, "ComleteStatus"),
                "developVdId", g(sos.get(0), "DevelopVdId")));
    }

    default List<Map<String, Object>> selectVendorByShortName(@Param("shortName") String shortName) {
        return TableQuery.select("Id, VdCategory", "VD_Vendor", W.of().eq("VdShortName", shortName));
    }

    default List<Map<String, Object>> selectVendorById(@Param("id") String id) {
        return TableQuery.select("VdShortName, VdCategory", "VD_Vendor", W.of().eq("Id", id));
    }

    // ==================== 余料入库 ====================

    default long countOddMtrInsByVd(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        W w = W.of().eq("VdId", vdId).eqIf(!isBlank(orderNum), "OrderNum", orderNum);
        if (!isBlank(orderNum)) {
            // 保持原 LIKE '%orderNum%' 语义
            W lk = W.of().eq("VdId", vdId).like("OrderNum", orderNum);
            return TableQuery.count("MTR_OddMtrInHeader", lk);
        }
        return TableQuery.count("MTR_OddMtrInHeader", w);
    }

    default List<Map<String, Object>> selectOddMtrInsByVd(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        W w = W.of().eq("VdId", vdId);
        if (!isBlank(orderNum)) {
            w.like("OrderNum", orderNum);
        }
        List<Map<String, Object>> rows = TableQuery.select(
                "HeadId, OrderNum, VdId, AuditStatus, Remark, CreateBy, CreateDate", "MTR_OddMtrInHeader", w);
        rows.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "CreateDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : slice(rows, limit, offset)) {
            out.add(rowMap(
                    "headId", g(r, "HeadId"),
                    "orderNum", g(r, "OrderNum"),
                    "vdId", g(r, "VdId"),
                    "auditStatus", g(r, "AuditStatus"),
                    "remark", g(r, "Remark"),
                    "createBy", g(r, "CreateBy"),
                    "createDate", g(r, "CreateDate")));
        }
        return out;
    }

    default long countVendorById(@Param("vdId") String vdId) {
        return TableQuery.count("VD_Vendor", W.of().eq("Id", vdId));
    }

    @Insert(
            """
            INSERT INTO MTR_OddMtrInHeader (HeadId, VdId, OrderNum, Remark, AuditStatus, CreateBy, CreateDate)
            VALUES (#{headId}, #{vdId}, #{orderNum}, #{remark}, 0, #{createBy}, NOW())
            """)
    int insertOddMtrInHeader(
            @Param("headId") String headId,
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    @Update(
            """
            UPDATE MTR_OddMtrInHeader SET Remark = #{remark}, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE HeadId = #{headId}
            """)
    int updateOddMtrInRemark(
            @Param("remark") String remark, @Param("modifyBy") String modifyBy, @Param("headId") String headId);

    @Delete("DELETE FROM MTR_OddMtrInLine WHERE HeadId = #{headId}")
    int deleteOddMtrInLinesByHead(@Param("headId") String headId);

    @Delete("DELETE FROM MTR_OddMtrInHeader WHERE HeadId = #{headId}")
    int deleteOddMtrInHeader(@Param("headId") String headId);

    default List<Map<String, Object>> selectOddMtrInLines(@Param("headId") String headId) {
        List<Map<String, Object>> lines = TableQuery.select(
                "LineId, HeadId, MtrOutOrderNum, MtrCodeId, InQty, WarehouseId, Remark, CreateDate",
                "MTR_OddMtrInLine",
                W.of().eq("HeadId", headId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        lines.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "CreateDate")), Comparator.nullsFirst(Comparator.naturalOrder())));
        Map<String, Map<String, Object>> codes = materielCodeMap(colSet(lines, r -> gs(r, "MtrCodeId")));
        Map<String, Map<String, Object>> maters = materielMap(colSet(codes.values(), c -> gs(c, "MtrId")));
        Map<String, Map<String, Object>> whs = indexByLast(
                inBatches(
                        colSet(lines, r -> gs(r, "WarehouseId")),
                        500,
                        chunk -> TableQuery.select("Id, WarehouseName", "MTR_Warehouse", W.of().in("Id", chunk))),
                r -> gs(r, "Id"),
                r -> r);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> l : lines) {
            Map<String, Object> mc = codes.get(gs(l, "MtrCodeId"));
            Map<String, Object> mm = mc == null ? null : maters.get(gs(mc, "MtrId"));
            Map<String, Object> w = whs.get(gs(l, "WarehouseId"));
            out.add(rowMap(
                    "lineId", g(l, "LineId"),
                    "headId", g(l, "HeadId"),
                    "mtrOutOrderNum", g(l, "MtrOutOrderNum"),
                    "mtrCodeId", g(l, "MtrCodeId"),
                    "itemCode", mc == null ? null : g(mc, "ItemCode"),
                    "itemName", mc == null ? null : g(mc, "ItemName"),
                    "mtrName", mm == null ? null : g(mm, "MtrName"),
                    "mtrUnit", mm == null ? null : g(mm, "MtrUnit"),
                    "inQty", g(l, "InQty"),
                    "warehouseId", g(l, "WarehouseId"),
                    "warehouseName", w == null ? null : g(w, "WarehouseName"),
                    "remark", g(l, "Remark"),
                    "createDate", g(l, "CreateDate")));
        }
        return out;
    }

    private static W oddLineKey(String headId, String mtrCodeId, String warehouseId) {
        W w = W.of().eq("HeadId", headId);
        // 原 SQL 使用 <=> 空安全等值
        if (mtrCodeId == null) {
            w.isNull("MtrCodeId");
        } else {
            w.eq("MtrCodeId", mtrCodeId);
        }
        if (warehouseId == null) {
            w.isNull("WarehouseId");
        } else {
            w.eq("WarehouseId", warehouseId);
        }
        return w;
    }

    default long countOddMtrInLine(
            @Param("headId") String headId,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("warehouseId") String warehouseId) {
        return TableQuery.count("MTR_OddMtrInLine", oddLineKey(headId, mtrCodeId, warehouseId));
    }

    @Insert(
            """
            INSERT INTO MTR_OddMtrInLine
              (LineId, HeadId, MtrOutOrderNum, MtrCodeId, InQty, WarehouseId, Remark, CreateBy, CreateDate)
            VALUES (#{lineId}, #{headId}, #{mtrOutOrderNum}, #{mtrCodeId}, #{inQty}, #{warehouseId},
                    #{remark}, #{createBy}, NOW())
            """)
    int insertOddMtrInLine(
            @Param("lineId") String lineId,
            @Param("headId") String headId,
            @Param("mtrOutOrderNum") String mtrOutOrderNum,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("inQty") Double inQty,
            @Param("warehouseId") String warehouseId,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    default long countOddMtrInLineExcluding(
            @Param("headId") String headId,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("warehouseId") String warehouseId,
            @Param("lineId") String lineId) {
        return TableQuery.count(
                "MTR_OddMtrInLine", oddLineKey(headId, mtrCodeId, warehouseId).ne("LineId", lineId));
    }

    @Update(
            """
            UPDATE MTR_OddMtrInLine
               SET MtrOutOrderNum = #{mtrOutOrderNum}, MtrCodeId = #{mtrCodeId}, InQty = #{inQty},
                   WarehouseId = #{warehouseId}, Remark = #{remark},
                   ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE LineId = #{lineId}
            """)
    int updateOddMtrInLine(
            @Param("mtrOutOrderNum") String mtrOutOrderNum,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("inQty") Double inQty,
            @Param("warehouseId") String warehouseId,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy,
            @Param("lineId") String lineId);

    @Delete("DELETE FROM MTR_OddMtrInLine WHERE LineId = #{lineId}")
    int deleteOddMtrInLine(@Param("lineId") String lineId);

    default List<Map<String, Object>> selectOddMtrInHeader(@Param("headId") String headId) {
        return TableQuery.select(
                "HeadId AS headId, VdId AS vdId, OrderNum AS orderNum, AuditStatus AS auditStatus",
                "MTR_OddMtrInHeader",
                W.of().eq("HeadId", headId));
    }

    default List<Map<String, Object>> selectOddMtrInLine(
            @Param("lineId") String lineId, @Param("headId") String headId) {
        return TableQuery.select(
                "LineId, HeadId",
                "MTR_OddMtrInLine",
                W.of().eq("LineId", lineId).eq("HeadId", headId));
    }

    default List<String> selectItemCodeById(@Param("id") String id) {
        return TableQuery.select("ItemCode", "MTR_MaterielCode", W.of().eq("Id", id)).stream()
                .map(r -> gs(r, "ItemCode"))
                .toList();
    }

    default List<String> selectWarehouseNameById(@Param("id") String id) {
        return TableQuery.select("WarehouseName", "MTR_Warehouse", W.of().eq("Id", id)).stream()
                .map(r -> gs(r, "WarehouseName"))
                .toList();
    }

    // ==================== 异常每日反馈 ====================

    default long countExceptions(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        List<Map<String, Object>> lines = ownedProductLines(nums, orderNum);
        if (lines.isEmpty()) {
            return 0;
        }
        Set<String> lineIds = colSet(lines, l -> gs(l, "LineId"));
        return inBatches(
                        lineIds,
                        500,
                        chunk -> List.of(countOf(
                                Exception.class,
                                Wrappers.<Exception>lambdaQuery().in(Exception::getPoProductLineId, chunk))))
                .stream()
                .mapToLong(Long::longValue)
                .sum();
    }

    default List<Map<String, Object>> selectExceptions(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> lines = ownedProductLines(nums, orderNum);
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> lineById = indexByLast(lines, l -> gs(l, "LineId"), l -> l);
        List<com.easywing.platform.scm.production.entity.Exception> exs = inBatches(
                lineById.keySet(),
                500,
                chunk -> listOf(
                        Exception.class, Wrappers.<Exception>lambdaQuery().in(Exception::getPoProductLineId, chunk)));
        if (exs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> headers = poHeaderMap(colSet(lines, l -> gs(l, "HeadId")));
        Map<String, Map<String, Object>> skcs = itemSkcMap(colSet(lines, l -> gs(l, "ItemSkcId")));
        Map<String, Map<String, Object>> codes = materielCodeMap(colSet(exs, Exception::getMtrCodeId));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Exception e : exs) {
            Map<String, Object> pl = lineById.get(e.getPoProductLineId());
            if (pl == null) {
                continue;
            }
            Map<String, Object> h = headers.get(gs(pl, "HeadId"));
            Map<String, Object> sk = skcs.get(gs(pl, "ItemSkcId"));
            Map<String, Object> mc = codes.get(e.getMtrCodeId());
            out.add(rowMap(
                    "id", e.getId(),
                    "poProductLineId", e.getPoProductLineId(),
                    "orderNum", h == null ? null : g(h, "OrderNum"),
                    "itemSkc", sk == null ? null : g(sk, "ItemSkc"),
                    "itemSpu", sk == null ? null : g(sk, "ItemSpu"),
                    "exceptionStatus", e.getExceptionStatus(),
                    "exceptionDate", e.getExceptionDate(),
                    "exceptionType", e.getExceptionType(),
                    "mtrCodeId", e.getMtrCodeId(),
                    "itemCode", mc == null ? null : g(mc, "ItemCode"),
                    "exceptionDesc", e.getExceptionDesc(),
                    "exceptionManage1", e.getExceptionManage1(),
                    "exceptionManage2", e.getExceptionManage2(),
                    "exceptionManage3", e.getExceptionManage3(),
                    "exceptionManage4", e.getExceptionManage4(),
                    "exceptionManage5", e.getExceptionManage5(),
                    "completeUser", e.getCompleteUser(),
                    "completeDate", e.getCompleteDate(),
                    "remark", e.getRemark(),
                    "createDate", e.getCreateDate()));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "createDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    @Insert(
            """
            INSERT INTO PDC_Exception
              (Id, PoProductLineId, ExceptionStatus, ExceptionDate, ExceptionType, MtrCodeId, VdMtrId,
               ExceptionDesc, Remark, CreateBy, CreateDate)
            VALUES (#{id}, #{lineId}, '待处理', #{exceptionDate}, #{exceptionType}, #{mtrCodeId}, #{vdMtrId},
                    #{exceptionDesc}, #{remark}, #{createBy}, NOW())
            """)
    int insertException(
            @Param("id") String id,
            @Param("lineId") String lineId,
            @Param("exceptionDate") LocalDateTime exceptionDate,
            @Param("exceptionType") String exceptionType,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("vdMtrId") String vdMtrId,
            @Param("exceptionDesc") String exceptionDesc,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    @Update(
            """
            UPDATE PDC_Exception
               SET PoProductLineId = #{lineId}, ExceptionDate = #{exceptionDate}, ExceptionType = #{exceptionType},
                   MtrCodeId = #{mtrCodeId}, VdMtrId = #{vdMtrId}, ExceptionDesc = #{exceptionDesc},
                   Remark = #{remark}, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateException(
            @Param("id") String id,
            @Param("lineId") String lineId,
            @Param("exceptionDate") LocalDateTime exceptionDate,
            @Param("exceptionType") String exceptionType,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("vdMtrId") String vdMtrId,
            @Param("exceptionDesc") String exceptionDesc,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy);

    @Update(
            """
            UPDATE PDC_Exception
               SET ExceptionStatus = '完成', CompleteUser = #{completeUser}, CompleteDate = NOW(),
                   ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int completeException(
            @Param("id") String id, @Param("completeUser") String completeUser, @Param("modifyBy") String modifyBy);

    @Delete("DELETE FROM PDC_Exception WHERE Id = #{id}")
    int deleteException(@Param("id") String id);

    default List<Map<String, Object>> selectProductLineWithHeader(@Param("lineId") String lineId) {
        List<Map<String, Object>> lines = productLinesByIds(List.of(lineId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> pl = lines.get(0);
        List<Map<String, Object>> heads = TableQuery.select(
                "OrderNum, HeadId, CreateDate", "PO_ProductHeader", W.of().eq("HeadId", gs(pl, "HeadId")));
        if (heads.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> h = heads.get(0);
        return List.of(rowMap(
                "lineId", g(pl, "LineId"),
                "itemSkcId", g(pl, "ItemSkcId"),
                "orderNum", g(h, "OrderNum"),
                "headId", g(h, "HeadId"),
                "createDate", g(h, "CreateDate")));
    }

    default List<Map<String, Object>> selectExceptionOwned(@Param("id") String id) {
        List<Exception> exs =
                listOf(Exception.class, Wrappers.<Exception>lambdaQuery().eq(Exception::getId, id));
        if (exs.isEmpty()) {
            return new ArrayList<>();
        }
        Exception e = exs.get(0);
        List<Map<String, Object>> lines = productLinesByIds(List.of(nvl(e.getPoProductLineId())));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> heads = TableQuery.select(
                "HeadId, OrderNum", "PO_ProductHeader", W.of().eq("HeadId", gs(lines.get(0), "HeadId")));
        if (heads.isEmpty() || countOrderAllotByOrderNum0(gs(heads.get(0), "OrderNum")) == 0) {
            return new ArrayList<>();
        }
        return List.of(rowMap(
                "id", e.getId(),
                "poProductLineId", e.getPoProductLineId(),
                "exceptionStatus", e.getExceptionStatus(),
                "exceptionType", e.getExceptionType(),
                "mtrCodeId", e.getMtrCodeId(),
                "completeUser", e.getCompleteUser(),
                "completeDate", e.getCompleteDate()));
    }

    default String selectExceptionOrderNum(@Param("id") String id) {
        List<Exception> exs =
                listOf(Exception.class, Wrappers.<Exception>lambdaQuery().eq(Exception::getId, id));
        if (exs.isEmpty()) {
            return null;
        }
        List<Map<String, Object>> lines =
                productLinesByIds(List.of(nvl(exs.get(0).getPoProductLineId())));
        if (lines.isEmpty()) {
            return null;
        }
        List<Map<String, Object>> heads =
                TableQuery.select("OrderNum", "PO_ProductHeader", W.of().eq("HeadId", gs(lines.get(0), "HeadId")));
        return heads.isEmpty() ? null : gs(heads.get(0), "OrderNum");
    }

    default List<String> selectItemSkcById(@Param("id") String id) {
        return TableQuery.select("ItemSkc", "DS_ItemSkc", W.of().eq("Id", id)).stream()
                .map(r -> gs(r, "ItemSkc"))
                .toList();
    }

    default long countExceptionNoType(@Param("lineId") String lineId, @Param("selfId") String selfId) {
        return countOf(
                Exception.class,
                Wrappers.<Exception>lambdaQuery()
                        .eq(Exception::getPoProductLineId, lineId)
                        .and(w -> w.isNull(Exception::getExceptionType).or().eq(Exception::getExceptionType, ""))
                        .ne(selfId != null, Exception::getId, selfId));
    }

    default long countExceptionMaterial(
            @Param("lineId") String lineId,
            @Param("type") String type,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("selfId") String selfId) {
        return countOf(
                Exception.class,
                Wrappers.<Exception>lambdaQuery()
                        .eq(Exception::getPoProductLineId, lineId)
                        .eq(Exception::getExceptionType, type)
                        .and(w -> {
                            if (mtrCodeId == null) {
                                w.isNull(Exception::getMtrCodeId);
                            } else {
                                w.eq(Exception::getMtrCodeId, mtrCodeId);
                            }
                        })
                        .ne(selfId != null, Exception::getId, selfId));
    }

    default long countExceptionOther(
            @Param("lineId") String lineId, @Param("type") String type, @Param("selfId") String selfId) {
        return countOf(
                Exception.class,
                Wrappers.<Exception>lambdaQuery()
                        .eq(Exception::getPoProductLineId, lineId)
                        .eq(Exception::getExceptionType, type)
                        .ne(selfId != null, Exception::getId, selfId));
    }

    // ==================== 确认合约货期 ====================

    default long countApplyStorageDates(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        List<Map<String, Object>> lines = ownedProductLines(nums, orderNum);
        if (lines.isEmpty()) {
            return 0;
        }
        Set<String> lineIds = colSet(lines, l -> gs(l, "LineId"));
        return inBatches(
                        lineIds,
                        500,
                        chunk -> List.of(countOf(
                                ApplyStorageDate.class,
                                Wrappers.<ApplyStorageDate>lambdaQuery()
                                        .in(ApplyStorageDate::getPoProductLineId, chunk))))
                .stream()
                .mapToLong(Long::longValue)
                .sum();
    }

    default List<Map<String, Object>> selectApplyStorageDates(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> lines = ownedProductLines(nums, orderNum);
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> lineById = indexByLast(lines, l -> gs(l, "LineId"), l -> l);
        Map<String, Map<String, Object>> headers = poHeaderMap(colSet(lines, l -> gs(l, "HeadId")));
        List<ApplyStorageDate> rows = inBatches(
                lineById.keySet(),
                500,
                chunk -> listOf(
                        ApplyStorageDate.class,
                        Wrappers.<ApplyStorageDate>lambdaQuery().in(ApplyStorageDate::getPoProductLineId, chunk)));
        List<Map<String, Object>> out = new ArrayList<>();
        for (ApplyStorageDate a : rows) {
            Map<String, Object> pl = lineById.get(a.getPoProductLineId());
            if (pl == null) {
                continue;
            }
            Map<String, Object> h = headers.get(gs(pl, "HeadId"));
            if (h == null) {
                continue;
            }
            out.add(rowMap(
                    "id", a.getId(),
                    "poProductLineId", a.getPoProductLineId(),
                    "orderNum", g(h, "OrderNum"),
                    "applyStorageDate", a.getApplyStorageDate(),
                    "auditStatus", i(g(rowMapEntity(a), "AuditStatus")),
                    "remark", a.getRemark(),
                    "createDate", a.getCreateDate()));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "createDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    private static Map<String, Object> rowMapEntity(Object entity) {
        return TableQuery.beanMap(entity);
    }

    @Insert(
            """
            INSERT INTO PDC_ApplyStorageDate
              (Id, PoProductLineId, ApplyStorageDate, Remark, AuditStatus, CreateBy, CreateDate)
            VALUES (#{id}, #{lineId}, #{applyStorageDate}, #{remark}, 0, #{createBy}, NOW())
            """)
    int insertApplyStorageDate(
            @Param("id") String id,
            @Param("lineId") String lineId,
            @Param("applyStorageDate") LocalDateTime applyStorageDate,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    @Update(
            """
            UPDATE PDC_ApplyStorageDate
               SET PoProductLineId = #{lineId}, ApplyStorageDate = #{applyStorageDate},
                   Remark = #{remark}, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateApplyStorageDate(
            @Param("id") String id,
            @Param("lineId") String lineId,
            @Param("applyStorageDate") LocalDateTime applyStorageDate,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy);

    @Delete("DELETE FROM PDC_ApplyStorageDate WHERE Id = #{id}")
    int deleteApplyStorageDate(@Param("id") String id);

    private static boolean ownedLineForVd(String lineId, String vdId) {
        if (lineId == null) {
            return false;
        }
        List<Map<String, Object>> lines =
                TableQuery.select("LineId, HeadId", "PO_ProductLine", W.of().eq("LineId", lineId));
        if (lines.isEmpty()) {
            return false;
        }
        List<Map<String, Object>> heads =
                TableQuery.select("OrderNum", "PO_ProductHeader", W.of().eq("HeadId", gs(lines.get(0), "HeadId")));
        if (heads.isEmpty()) {
            return false;
        }
        return countOrderAllotByOrderNumAndVd0(gs(heads.get(0), "OrderNum"), vdId) > 0;
    }

    default List<Map<String, Object>> selectApplyStorageDateOwned(@Param("id") String id, @Param("vdId") String vdId) {
        List<ApplyStorageDate> rows = listOf(
                ApplyStorageDate.class, Wrappers.<ApplyStorageDate>lambdaQuery().eq(ApplyStorageDate::getId, id));
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }
        ApplyStorageDate a = rows.get(0);
        if (!ownedLineForVd(a.getPoProductLineId(), vdId)) {
            return new ArrayList<>();
        }
        return List.of(rowMap(
                "id", a.getId(),
                "poProductLineId", a.getPoProductLineId(),
                "auditStatus", i(g(rowMapEntity(a), "AuditStatus"))));
    }

    default long countDuplicateApplyStorageDate(@Param("lineId") String lineId, @Param("selfId") String selfId) {
        return countOf(
                ApplyStorageDate.class,
                Wrappers.<ApplyStorageDate>lambdaQuery()
                        .eq(ApplyStorageDate::getPoProductLineId, lineId)
                        .ne(selfId != null, ApplyStorageDate::getId, selfId));
    }

    // ==================== 申请关单 ====================

    private static Map<String, Map<String, Object>> ownedHeaders(Set<String> nums, String orderNum) {
        Map<String, Map<String, Object>> headers = poHeaderMap(nums);
        if (isBlank(orderNum)) {
            return headers;
        }
        return headers.values().stream()
                .filter(h -> nvl(gs(h, "OrderNum")).contains(orderNum))
                .collect(Collectors.toMap(h -> gs(h, "HeadId"), h -> h, (a, b) -> a));
    }

    default long countApplyCloseDates(@Param("vdId") String vdId, @Param("orderNum") String orderNum) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return 0;
        }
        Map<String, Map<String, Object>> headers = ownedHeaders(nums, orderNum);
        if (headers.isEmpty()) {
            return 0;
        }
        return inBatches(
                        headers.keySet(),
                        500,
                        chunk -> List.of(countOf(
                                ApplyPoCloseDate.class,
                                Wrappers.<ApplyPoCloseDate>lambdaQuery()
                                        .in(ApplyPoCloseDate::getPoProductHeadId, chunk))))
                .stream()
                .mapToLong(Long::longValue)
                .sum();
    }

    default List<Map<String, Object>> selectApplyCloseDates(
            @Param("vdId") String vdId,
            @Param("orderNum") String orderNum,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        Set<String> nums = allottedNums(vdId);
        if (nums.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> headers = ownedHeaders(nums, orderNum);
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        List<ApplyPoCloseDate> rows = inBatches(
                headers.keySet(),
                500,
                chunk -> listOf(
                        ApplyPoCloseDate.class,
                        Wrappers.<ApplyPoCloseDate>lambdaQuery().in(ApplyPoCloseDate::getPoProductHeadId, chunk)));
        List<Map<String, Object>> out = new ArrayList<>();
        for (ApplyPoCloseDate a : rows) {
            Map<String, Object> h = headers.get(a.getPoProductHeadId());
            if (h == null) {
                continue;
            }
            out.add(rowMap(
                    "id", a.getId(),
                    "poProductHeadId", a.getPoProductHeadId(),
                    "orderNum", g(h, "OrderNum"),
                    "applyCloseDate", a.getApplyCloseDate(),
                    "auditStatus", i(g(rowMapEntity(a), "AuditStatus")),
                    "remark", a.getRemark(),
                    "createDate", a.getCreateDate()));
        }
        out.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "createDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        return slice(out, limit, offset);
    }

    @Insert(
            """
            INSERT INTO PDC_ApplyPoCloseDate
              (Id, PoProductHeadId, ApplyCloseDate, Remark, AuditStatus, CreateBy, CreateDate)
            VALUES (#{id}, #{headId}, #{applyCloseDate}, #{remark}, 0, #{createBy}, NOW())
            """)
    int insertApplyPoCloseDate(
            @Param("id") String id,
            @Param("headId") String headId,
            @Param("applyCloseDate") LocalDateTime applyCloseDate,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    @Update(
            """
            UPDATE PDC_ApplyPoCloseDate
               SET PoProductHeadId = #{headId}, ApplyCloseDate = #{applyCloseDate},
                   Remark = #{remark}, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateApplyPoCloseDate(
            @Param("id") String id,
            @Param("headId") String headId,
            @Param("applyCloseDate") LocalDateTime applyCloseDate,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy);

    @Delete("DELETE FROM PDC_ApplyPoCloseDate WHERE Id = #{id}")
    int deleteApplyPoCloseDate(@Param("id") String id);

    default List<Map<String, Object>> selectApplyCloseDateOwned(@Param("id") String id, @Param("vdId") String vdId) {
        List<ApplyPoCloseDate> rows = listOf(
                ApplyPoCloseDate.class, Wrappers.<ApplyPoCloseDate>lambdaQuery().eq(ApplyPoCloseDate::getId, id));
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }
        ApplyPoCloseDate a = rows.get(0);
        List<Map<String, Object>> heads =
                TableQuery.select("OrderNum", "PO_ProductHeader", W.of().eq("HeadId", nvl(a.getPoProductHeadId())));
        if (heads.isEmpty() || countOrderAllotByOrderNumAndVd0(gs(heads.get(0), "OrderNum"), vdId) == 0) {
            return new ArrayList<>();
        }
        return List.of(rowMap(
                "id", a.getId(),
                "poProductHeadId", a.getPoProductHeadId(),
                "auditStatus", i(g(rowMapEntity(a), "AuditStatus"))));
    }

    default List<Map<String, Object>> selectPoHeaderByOrderNum(@Param("orderNum") String orderNum) {
        return TableQuery.select(
                "HeadId AS headId, OrderNum AS orderNum, AcctStatus AS acctStatus",
                "PO_ProductHeader",
                W.of().eq("OrderNum", orderNum));
    }

    default long countAccountLineByOrderNum(@Param("orderNum") String orderNum) {
        return TableQuery.count("FNC_AccountLine", W.of().eq("OrderNum", orderNum));
    }

    default LocalDateTime selectMaxReqDateByOrderNum(@Param("orderNum") String orderNum) {
        List<String> headIds = TableQuery.select("HeadId", "PO_ProductHeader", W.of().eq("OrderNum", orderNum)).stream()
                .map(h -> gs(h, "HeadId"))
                .filter(Objects::nonNull)
                .toList();
        if (headIds.isEmpty()) {
            return null;
        }
        List<Map<String, Object>> lines = inBatches(
                headIds,
                500,
                chunk -> TableQuery.select(
                        "NewReqStorageDate, StorageOntimeDate", "PO_ProductLine", W.of().in("HeadId", chunk)));
        LocalDateTime max = null;
        for (Map<String, Object> l : lines) {
            Object raw = g(l, "NewReqStorageDate") != null ? g(l, "NewReqStorageDate") : g(l, "StorageOntimeDate");
            LocalDateTime v = dt(raw);
            if (v != null && (max == null || v.isAfter(max))) {
                max = v;
            }
        }
        return max;
    }

    default long countActiveApplyPoCloseDate(@Param("headId") String headId, @Param("selfId") String selfId) {
        return m(
                ApplyPoCloseDate.class,
                b -> b.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ApplyPoCloseDate>()
                        .eq("PoProductHeadId", headId)
                        .and(w -> w.isNull("AuditStatus").or().ne("AuditStatus", 3))
                        .ne(selfId != null, "Id", selfId)));
    }

    // ==================== 供应商发票抬头 ====================

    default List<Map<String, Object>> selectInvoiceInfosByVd(@Param("vdId") String vdId) {
        List<Map<String, Object>> vds = TableQuery.select("Id, VdShortName", "VD_Vendor", W.of().eq("Id", vdId));
        if (vds.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> vd = vds.get(0);
        List<Map<String, Object>> infos =
                TableQuery.select("Id, InvoiceTitle, IsEnabled, Remark", "VD_InvoiceInfo", W.of().eq("VdId", vdId));
        List<Map<String, Object>> out = new ArrayList<>();
        if (infos.isEmpty()) {
            out.add(rowMap(
                    "vdId", g(vd, "Id"),
                    "vdShortName", g(vd, "VdShortName"),
                    "id", null,
                    "invoiceTitle", null,
                    "isEnabled", null,
                    "remark", null));
            return out;
        }
        for (Map<String, Object> i : infos) {
            out.add(rowMap(
                    "vdId", g(vd, "Id"),
                    "vdShortName", g(vd, "VdShortName"),
                    "id", g(i, "Id"),
                    "invoiceTitle", g(i, "InvoiceTitle"),
                    "isEnabled", g(i, "IsEnabled"),
                    "remark", g(i, "Remark")));
        }
        return out;
    }

    default List<String> selectInvoiceIdsByVd(@Param("vdId") String vdId) {
        return TableQuery.select("Id", "VD_InvoiceInfo", W.of().eq("VdId", vdId)).stream()
                .map(r -> gs(r, "Id"))
                .toList();
    }

    @Insert(
            """
            INSERT INTO VD_InvoiceInfo (Id, VdId, InvoiceTitle, IsEnabled, Remark, CreateBy, CreateDate)
            VALUES (#{id}, #{vdId}, #{invoiceTitle}, #{isEnabled}, #{remark}, #{createBy}, NOW())
            """)
    int insertInvoiceInfo(
            @Param("id") String id,
            @Param("vdId") String vdId,
            @Param("invoiceTitle") String invoiceTitle,
            @Param("isEnabled") Boolean isEnabled,
            @Param("remark") String remark,
            @Param("createBy") String createBy);

    @Insert(
            """
            INSERT INTO VD_InvoiceInfo
              (Id, VdId, InvoiceTitle, IsEnabled, Remark, CreateBy, CreateDate, ModifyBy, ModifyDate)
            VALUES (#{id}, #{vdId}, #{invoiceTitle}, #{isEnabled}, #{remark}, #{createBy}, NOW(),
                    #{modifyBy}, NOW())
            """)
    int insertInvoiceInfoWithModify(
            @Param("id") String id,
            @Param("vdId") String vdId,
            @Param("invoiceTitle") String invoiceTitle,
            @Param("isEnabled") Boolean isEnabled,
            @Param("remark") String remark,
            @Param("createBy") String createBy,
            @Param("modifyBy") String modifyBy);

    default List<String> selectInvoiceInfoOwner(@Param("id") String id) {
        return TableQuery.select("VdId", "VD_InvoiceInfo", W.of().eq("Id", id)).stream()
                .map(r -> gs(r, "VdId"))
                .toList();
    }

    @Update(
            """
            UPDATE VD_InvoiceInfo
               SET InvoiceTitle = #{invoiceTitle}, IsEnabled = #{isEnabled}, Remark = #{remark},
                   ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateInvoiceInfo(
            @Param("id") String id,
            @Param("invoiceTitle") String invoiceTitle,
            @Param("isEnabled") Boolean isEnabled,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy);

    @Delete("DELETE FROM VD_InvoiceInfo WHERE Id = #{id}")
    int deleteInvoiceInfo(@Param("id") String id);

    // ==================== 物料供应商评审 ====================

    default long countMaterialReviewsByVd(@Param("vdId") String vdId) {
        return TableQuery.count("VD_MtrVdReview", W.of().eq("VdId", vdId));
    }

    default List<Map<String, Object>> selectMaterialReviewsByVd(
            @Param("vdId") String vdId, @Param("limit") int limit, @Param("offset") int offset) {
        List<Map<String, Object>> reviews = TableQuery.select(
                "Id, VdId, CurRevCycle, CurRevStatus, CurValidityStart, CurValidityEnd, NewRevCycle, "
                        + "NewValidityStart, NewValidityEnd, AuditStatus, Remark, CreateDate",
                "VD_MtrVdReview",
                W.of().eq("VdId", vdId));
        if (reviews.isEmpty()) {
            return new ArrayList<>();
        }
        reviews.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "CreateDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> pageRows = slice(reviews, limit, offset);
        if (pageRows.isEmpty()) {
            return pageRows;
        }
        Map<String, Map<String, Object>> vendors = vendorMap(colSet(pageRows, r -> gs(r, "VdId")));
        Map<String, Map<String, Object>> sums = indexByLast(
                TableQuery.select(
                        "VdId, MtrPoAmtTotal, MtrPoAmtTotal1M, MtrPoFirstDate, MtrPoLastDate",
                        "VD_VendorSum",
                        W.of().in("VdId", colSet(pageRows, r -> gs(r, "VdId")))),
                r -> gs(r, "VdId"),
                r -> r);
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : pageRows) {
            Map<String, Object> vd = vendors.get(gs(r, "VdId"));
            Map<String, Object> vs = sums.get(gs(r, "VdId"));
            Object endRaw = g(r, "CurValidityEnd");
            Long validityDays = null;
            if (endRaw != null) {
                LocalDate endDate = dt(endRaw) == null
                        ? LocalDate.parse(String.valueOf(endRaw).substring(0, 10))
                        : dt(endRaw).toLocalDate();
                long diff = ChronoUnit.DAYS.between(today, endDate);
                validityDays = diff < 0 ? 0L : diff + 1L;
            }
            out.add(rowMap(
                    "id", g(r, "Id"),
                    "vdId", g(r, "VdId"),
                    "curRevCycle", g(r, "CurRevCycle"),
                    "curRevStatus", g(r, "CurRevStatus"),
                    "curValidityStart", g(r, "CurValidityStart"),
                    "curValidityEnd", g(r, "CurValidityEnd"),
                    "validityDays", validityDays,
                    "newRevCycle", g(r, "NewRevCycle"),
                    "newValidityStart", g(r, "NewValidityStart"),
                    "newValidityEnd", g(r, "NewValidityEnd"),
                    "auditStatus", g(r, "AuditStatus"),
                    "remark", g(r, "Remark"),
                    "vdCode", vd == null ? null : g(vd, "VdCodeOld"),
                    "vdShortName", vd == null ? null : g(vd, "VdShortName"),
                    "vdName", vd == null ? null : g(vd, "VdName"),
                    "vdCategory", vd == null ? null : g(vd, "VdCategory"),
                    "mtrVdLevel", vd == null ? null : g(vd, "MtrVdLevel"),
                    "mtrPoAmtTotal", vs == null ? null : g(vs, "MtrPoAmtTotal"),
                    "mtrPoAmtTotal1M", vs == null ? null : g(vs, "MtrPoAmtTotal1M"),
                    "mtrPoFirstDate", vs == null ? null : g(vs, "MtrPoFirstDate"),
                    "mtrPoLastDate", vs == null ? null : g(vs, "MtrPoLastDate")));
        }
        return out;
    }

    default List<Map<String, Object>> selectMaterialReviewById(@Param("id") String id) {
        return TableQuery.select("Id, VdId, AuditStatus", "VD_MtrVdReview", W.of().eq("Id", id));
    }

    @Update(
            """
            UPDATE VD_MtrVdReview
               SET NewRevCycle = #{newCycle}, NewValidityStart = #{start}, NewValidityEnd = #{end},
                   Remark = #{remark}, AuditStatus = 0, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateMaterialReviewReaudit(
            @Param("id") String id,
            @Param("newCycle") String newCycle,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy);

    @Update(
            """
            UPDATE VD_MtrVdReview
               SET NewRevCycle = #{newCycle}, NewValidityStart = #{start}, NewValidityEnd = #{end},
                   Remark = #{remark}, ModifyBy = #{modifyBy}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateMaterialReview(
            @Param("id") String id,
            @Param("newCycle") String newCycle,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("remark") String remark,
            @Param("modifyBy") String modifyBy);
}
