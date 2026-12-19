package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.easywing.platform.scm.production.entity.MtrOutCheck;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 需检测物料-送检清单查询（原系统 {@code PDC/MtrOutCheck/Reg_Data} 的 SQL 逻辑移植）
 * <p>
 * 数据来源与推导链（不含 PDC_MtrOutCheck 主表，它仅作为“是否已登记”的左连接标记）：
 * <pre>
 * PO_ProductHeader + PO_ProductLine  采购制单明细
 *   → DS_ItemSkc / BASE_Color        商品与颜色
 *   → FNC_CostAccountHeader/Line     成本核算明细（优先价/用量）
 *   → DS_DevBomHeader/DS_DevBomLine  开发 BOM（成本缺失时回退）
 *   → DS_BomMtrOutCheck              技术属性标记 IsNeedCheck（是否需要检测）
 *   → PDC_MtrOutCheck (LEFT JOIN)    已登记的外检记录（判定“待新建/已新建”）
 *   → V_MTR_MtrInfo                  物料综合信息（过滤 IsNeedOutCheck=1）
 * </pre>
 * 单价优先级：成本核算 NewUnitPrice > UnitPrice > 物料当前价；
 * 用量优先级：成本核算 NewUnitQty > UnitQty > BOM NewUseNum > ItemUseNum > UseNum。
 * <p>
 * 原派生表多表 JOIN 已拆分为多个单表查询在 Java 内存合并（{@link #buildRegRows}）：
 * 每次按单表读取 PO_ProductHeader/Line、DS_ItemSkc、BASE_Color、FNC_CostAccountHeader/Line、
 * PDC_OrderAllot、VD_Vendor、DS_DevBomHeader/Line、DS_BomMtrOutCheck、PDC_MtrOutCheck、V_MTR_MtrInfo，
 * 在内存中按原 JOIN 条件（内连接过滤 + 左连接补空）合并成与原派生表一致的行集。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface MtrOutCheckRegMapper {

    // ==================== 工具 ====================

    private static String s(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static String nvl(String v) {
        return v == null ? "" : v;
    }

    private static boolean isBlank(String v) {
        return v == null || v.trim().isEmpty();
    }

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

    private static Object firstNonNull(Object... vals) {
        for (Object v : vals) {
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    private static Map<String, Object> rowMap(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int j = 0; j + 1 < kv.length; j += 2) {
            m.put(String.valueOf(kv[j]), kv[j + 1]);
        }
        return m;
    }

    private static String inMarks(int n) {
        StringBuilder sb = new StringBuilder();
        for (int j = 0; j < n; j++) {
            if (j > 0) {
                sb.append(',');
            }
            sb.append('{').append(j).append('}');
        }
        return sb.toString();
    }

    private static <T> List<List<T>> chunks(java.util.Collection<T> vals, int batch) {
        List<List<T>> out = new ArrayList<>();
        List<T> list = new ArrayList<>(vals);
        for (int j = 0; j < list.size(); j += batch) {
            out.add(list.subList(j, Math.min(j + batch, list.size())));
        }
        return out;
    }

    private static <K, V> Map<K, V> indexOne(List<Map<String, Object>> rows, Function<Map<String, Object>, K> key) {
        Map<K, V> m = new HashMap<>();
        for (Map<String, Object> r : rows) {
            K k = key.apply(r);
            if (k != null) {
                m.putIfAbsent(k, (V) r);
            }
        }
        return m;
    }

    private static <K> Map<K, List<Map<String, Object>>> groupBy(
            List<Map<String, Object>> rows, Function<Map<String, Object>, K> key) {
        Map<K, List<Map<String, Object>>> m = new HashMap<>();
        for (Map<String, Object> r : rows) {
            K k = key.apply(r);
            if (k != null) {
                m.computeIfAbsent(k, x -> new ArrayList<>()).add(r);
            }
        }
        return m;
    }

    private static boolean isFabricType(String mtrType) {
        return "主面料".equals(mtrType) || (mtrType != null && (mtrType.startsWith("里料") || mtrType.startsWith("配料")));
    }

    private static String orderStatusText(Object status) {
        if (status == null) {
            return null;
        }
        int st = status instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(status));
        return switch (st) {
            case 0 -> "待分配";
            case 1 -> "生产中";
            case 2 -> "完成";
            case 3 -> "取消";
            default -> null;
        };
    }

    private static double dbl(Object v) {
        if (v == null) {
            return 0d;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            return 0d;
        }
    }

    private static LocalDateTime dth(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof LocalDateTime ldt) {
            return ldt;
        }
        String str = String.valueOf(v).trim();
        if (str.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(str.length() == 10 ? str + "T00:00:00" : str.replace(' ', 'T'));
    }

    /** 行上按日期列取可比较值（用于过滤与排序） */
    private static LocalDateTime dateOf(Object v) {
        if (v instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (v instanceof java.sql.Date d) {
            return d.toLocalDate().atStartOfDay();
        }
        if (v instanceof java.util.Date d) {
            return new java.sql.Timestamp(d.getTime()).toLocalDateTime();
        }
        return dth(v);
    }

    // ==================== 主查询逻辑（内存合并） ====================

    /** 派生表合并后的原始行（未应用 keyword/onlyUnchecked 过滤） */
    private static List<Map<String, Object>> buildRegRows(
            String poBeginDate,
            String poEndDate,
            boolean keywordFilter,
            String keyword,
            boolean onlyUnchecked,
            boolean countMode) {
        // 1. PO_ProductHeader（createDate 过滤在内存做，兼容字符串/时间类型）
        List<Map<String, Object>> headers = SqlRunner.db()
                .selectList("SELECT HeadId, OrderNum, OrderCategory, OrderStatus, OrderStatusText, ItemSkcIdMax, "
                        + "CreateDate, DsId, OrgId, OrganizationId FROM PO_ProductHeader");
        LocalDateTime beginDt = dateOf(poBeginDate);
        LocalDateTime endDt = dateOf(poEndDate);
        if (beginDt != null || endDt != null) {
            headers = headers.stream()
                    .filter(h -> {
                        LocalDateTime cd = dateOf(g(h, "CreateDate"));
                        if (cd == null) {
                            return false;
                        }
                        return (beginDt == null || !cd.isBefore(beginDt)) && (endDt == null || cd.isBefore(endDt));
                    })
                    .toList();
        }
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> headIds = headers.stream()
                .map(h -> gs(h, "HeadId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<String> orderNums = headers.stream()
                .map(h -> gs(h, "OrderNum"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<String> dsIds = headers.stream()
                .map(h -> gs(h, "DsId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 2. PO_ProductLine（按 HeadId）JOIN DS_ItemSkc（SKC → ItemSpu/ItemSkc/ColorId）JOIN BASE_Color
        List<Map<String, Object>> lines = new ArrayList<>();
        for (List<String> chunk : chunks(headIds, 500)) {
            lines.addAll(SqlRunner.db()
                    .selectList(
                            "SELECT LineId, HeadId, ItemSkcId, Qty_Total FROM PO_ProductLine WHERE HeadId IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray()));
        }
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> skcIds = lines.stream()
                .map(l -> gs(l, "ItemSkcId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, Map<String, Object>> skcs = new HashMap<>();
        for (List<String> chunk : chunks(skcIds, 500)) {
            for (Map<String, Object> sk : SqlRunner.db()
                    .selectList(
                            "SELECT Id, ItemSpu, ItemSkc, ColorId FROM DS_ItemSkc WHERE Id IN (" + inMarks(chunk.size())
                                    + ")",
                            chunk.toArray())) {
                skcs.putIfAbsent(gs(sk, "Id"), sk);
            }
        }
        Set<String> colorIds = skcs.values().stream()
                .map(c -> gs(c, "ColorId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, Map<String, Object>> colors = new HashMap<>();
        for (List<String> chunk : chunks(colorIds, 500)) {
            for (Map<String, Object> c : SqlRunner.db()
                    .selectList(
                            "SELECT Id, Name, Code FROM BASE_Color WHERE Id IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                colors.putIfAbsent(gs(c, "Id"), c);
            }
        }

        // 3. FNC_CostAccountHeader（BillNo=OrderNum, SkcCode=ItemSkc, AuditStatus NOT IN (0,2)）
        Map<String, List<Map<String, Object>>> costHeadByNoSkc = new HashMap<>();
        for (List<String> chunk : chunks(orderNums, 500)) {
            for (Map<String, Object> ch : SqlRunner.db()
                    .selectList(
                            "SELECT HeadId, BillNo, SkcCode, AuditStatus FROM FNC_CostAccountHeader WHERE BillNo IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                Object as = g(ch, "AuditStatus");
                if (as == null) {
                    continue;
                }
                int a = as instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(as));
                if (a == 0 || a == 2) {
                    continue;
                }
                costHeadByNoSkc
                        .computeIfAbsent(gs(ch, "BillNo") + "\u0001" + gs(ch, "SkcCode"), k -> new ArrayList<>())
                        .add(ch);
            }
        }
        // 成本核算明细（仅面料类）
        Set<String> costHeadIds = costHeadByNoSkc.values().stream()
                .flatMap(List::stream)
                .map(ch -> gs(ch, "HeadId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, List<Map<String, Object>>> costLinesByHead = new HashMap<>();
        for (List<String> chunk : chunks(costHeadIds, 500)) {
            for (Map<String, Object> cl : SqlRunner.db()
                    .selectList(
                            "SELECT LineId, HeadId, MtrType, VdMtrId, UnitPrice, NewUnitPrice, UnitQty, NewUnitQty "
                                    + "FROM FNC_CostAccountLine WHERE HeadId IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                if (isFabricType(gs(cl, "MtrType"))) {
                    costLinesByHead
                            .computeIfAbsent(gs(cl, "HeadId"), k -> new ArrayList<>())
                            .add(cl);
                }
            }
        }

        // 4. PDC_OrderAllot（OrderNum → VdId）LEFT JOIN VD_Vendor
        Map<String, List<Map<String, Object>>> allocsByOrder = new HashMap<>();
        for (List<String> chunk : chunks(orderNums, 500)) {
            for (Map<String, Object> oa : SqlRunner.db()
                    .selectList(
                            "SELECT Id, OrderNum, VdId FROM PDC_OrderAllot WHERE OrderNum IN (" + inMarks(chunk.size())
                                    + ")",
                            chunk.toArray())) {
                allocsByOrder
                        .computeIfAbsent(gs(oa, "OrderNum"), k -> new ArrayList<>())
                        .add(oa);
            }
        }
        Set<String> vdIds = allocsByOrder.values().stream()
                .flatMap(List::stream)
                .map(a -> gs(a, "VdId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, Map<String, Object>> vendors = new HashMap<>();
        for (List<String> chunk : chunks(vdIds, 500)) {
            for (Map<String, Object> v : SqlRunner.db()
                    .selectList(
                            "SELECT Id, VdShortName FROM VD_Vendor WHERE Id IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                vendors.putIfAbsent(gs(v, "Id"), v);
            }
        }

        // 5. DS_DevBomHeader（BomStatus='大货' OR AuditStatus NOT IN (0,2)）JOIN DS_DevBomLine（IsEnabled=0、面料类）
        Map<String, List<Map<String, Object>>> bomLinesByHead = new HashMap<>();
        Set<String> bomColorIds = new HashSet<>();
        Set<String> bomDsIds = new HashSet<>();
        for (List<String> chunk : chunks(dsIds, 500)) {
            List<Map<String, Object>> bomHeads = SqlRunner.db()
                    .selectList(
                            "SELECT HeadId, DsId, ColorId, BomStatus, AuditStatus, Category FROM DS_DevBomHeader "
                                    + "WHERE DsId IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray());
            List<Map<String, Object>> validHeads = new ArrayList<>();
            for (Map<String, Object> bh : bomHeads) {
                Object as = g(bh, "AuditStatus");
                boolean auditOk = true;
                if (as != null) {
                    int a = as instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(as));
                    auditOk = a != 0 && a != 2;
                }
                if ("大货".equals(gs(bh, "BomStatus")) || auditOk) {
                    if ("齐色样".equals(gs(bh, "Category"))) {
                        validHeads.add(bh);
                    }
                }
            }
            if (validHeads.isEmpty()) {
                continue;
            }
            Set<String> bomHeadIds = validHeads.stream()
                    .map(h -> gs(h, "HeadId"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            for (List<String> hChunk : chunks(bomHeadIds, 500)) {
                for (Map<String, Object> bl : SqlRunner.db()
                        .selectList(
                                "SELECT LineId, HeadId, MtrCatagory, VdMtrId, UseNum, ItemUseNum, NewUseNum, IsEnabled "
                                        + "FROM DS_DevBomLine WHERE HeadId IN (" + inMarks(hChunk.size()) + ")",
                                hChunk.toArray())) {
                    Object en = g(bl, "IsEnabled");
                    boolean enabledOk = en == null
                            || (en instanceof Number n && n.intValue() == 0)
                            || "0".equals(String.valueOf(en));
                    if (!enabledOk || !isFabricType(gs(bl, "MtrCatagory"))) {
                        continue;
                    }
                    bomLinesByHead
                            .computeIfAbsent(gs(bl, "HeadId"), k -> new ArrayList<>())
                            .add(bl);
                }
            }
            for (Map<String, Object> bh : validHeads) {
                if (g(bh, "ColorId") != null) {
                    bomColorIds.add(gs(bh, "ColorId"));
                }
                if (g(bh, "DsId") != null) {
                    bomDsIds.add(gs(bh, "DsId"));
                }
            }
        }
        Set<String> allColorIds = new HashSet<>(colorIds);
        allColorIds.addAll(bomColorIds);
        for (List<String> chunk : chunks(allColorIds, 500)) {
            for (Map<String, Object> c : SqlRunner.db()
                    .selectList(
                            "SELECT Id, Name, Code FROM BASE_Color WHERE Id IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                colors.putIfAbsent(gs(c, "Id"), c);
            }
        }

        // 6. 装配 a 行：(ph JOIN pl JOIN skc JOIN color) LEFT JOIN cah/costLine LEFT JOIN oa/vd LEFT JOIN dbom
        List<Map<String, Object>> aRows = new ArrayList<>();
        Map<String, Map<String, Object>> headerById = new HashMap<>();
        for (Map<String, Object> h : headers) {
            headerById.putIfAbsent(gs(h, "HeadId"), h);
        }
        for (Map<String, Object> pl : lines) {
            Map<String, Object> ph = headerById.get(gs(pl, "HeadId"));
            if (ph == null) {
                continue;
            }
            Map<String, Object> skc = skcs.get(gs(pl, "ItemSkcId"));
            if (skc == null) {
                continue;
            }
            Map<String, Object> color = colors.get(gs(skc, "ColorId"));
            if (color == null) {
                continue;
            }
            String orderNum = gs(ph, "OrderNum");
            String itemSkc = gs(skc, "ItemSkc");
            String dsId = gs(ph, "DsId");
            String colorId = gs(skc, "ColorId");
            List<Map<String, Object>> costHeads =
                    costHeadByNoSkc.getOrDefault(orderNum + "\u0001" + itemSkc, List.of());
            List<Map<String, Object>> costLines = new ArrayList<>();
            for (Map<String, Object> ch : costHeads) {
                costLines.addAll(costLinesByHead.getOrDefault(gs(ch, "HeadId"), List.of()));
            }
            if (costLines.isEmpty()) {
                costLines = java.util.Collections.singletonList(null);
            }
            List<Map<String, Object>> allocs = allocsByOrder.get(orderNum);
            if (allocs == null || allocs.isEmpty()) {
                allocs = java.util.Collections.singletonList(null);
            }
            for (Map<String, Object> cl : costLines) {
                for (Map<String, Object> oa : allocs) {
                    String vdId = oa == null ? null : gs(oa, "VdId");
                    Map<String, Object> vd = vdId == null ? null : vendors.get(vdId);
                    Map<String, Object> a = new LinkedHashMap<>();
                    a.put("OrgId", g(ph, "OrgId"));
                    a.put("OrganizationId", g(ph, "OrganizationId"));
                    a.put("DsId", dsId);
                    a.put("ColorId", colorId);
                    a.put("OrderNum", orderNum);
                    a.put("OrderCategory", g(ph, "OrderCategory"));
                    a.put("OrderStatus", g(ph, "OrderStatus"));
                    a.put("OrderStatusText", orderStatusText(g(ph, "OrderStatus")));
                    a.put("ItemSpu", g(skc, "ItemSpu"));
                    a.put("ItemSkc", itemSkc);
                    a.put(
                            "ColorFullName",
                            color.get("Name") == null || color.get("Code") == null
                                    ? null
                                    : color.get("Name") + "(" + color.get("Code") + ")");
                    a.put("VdId", vdId);
                    a.put("VdShortName", vd == null ? null : g(vd, "VdShortName"));
                    a.put("CalLineId", cl == null ? null : g(cl, "LineId"));
                    a.put("VdMtrId0", cl == null ? null : g(cl, "VdMtrId"));
                    a.put("MtrType", cl == null ? null : g(cl, "MtrType"));
                    a.put("_UnitPrice", cl == null ? null : firstNonNull(g(cl, "NewUnitPrice"), g(cl, "UnitPrice")));
                    a.put("_UnitQty", cl == null ? null : firstNonNull(g(cl, "NewUnitQty"), g(cl, "UnitQty")));
                    a.put("PoQty", g(pl, "Qty_Total"));
                    aRows.add(a);
                }
            }
        }
        if (aRows.isEmpty()) {
            return new ArrayList<>();
        }

        // 7. dbom 行：(devBomHeader JOIN devBomLine) → 展开为 (DsId, ColorId, VdMtrId, MtrCatagory, UseNum)
        Map<String, List<Map<String, Object>>> dbomByDsColor = new HashMap<>();
        for (Map.Entry<String, List<Map<String, Object>>> e : bomLinesByHead.entrySet()) {
            // 找回该 HeadId 对应的 DsId/ColorId 需要编号→bom header 的映射，这里改由重新索引
            // （bomLinesByHead 的 key 无 DsId/ColorId；下方另建 bomHeaderById）
            // 占位：由下方 bomHeaderById 填充，见循环后处理
            break;
        }
        Map<String, Map<String, Object>> bomHeaderById = new HashMap<>();
        for (List<String> chunk : chunks(dsIds, 500)) {
            for (Map<String, Object> bh : SqlRunner.db()
                    .selectList(
                            "SELECT HeadId, DsId, ColorId, BomStatus, AuditStatus, Category FROM DS_DevBomHeader WHERE DsId IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                bomHeaderById.putIfAbsent(gs(bh, "HeadId"), bh);
            }
        }
        for (Map.Entry<String, List<Map<String, Object>>> e : bomLinesByHead.entrySet()) {
            Map<String, Object> bh = bomHeaderById.get(e.getKey());
            if (bh == null) {
                continue;
            }
            String key = gs(bh, "DsId") + "\u0001" + gs(bh, "ColorId");
            for (Map<String, Object> bl : e.getValue()) {
                Map<String, Object> dbom = new LinkedHashMap<>(bl);
                dbom.put("DsId1", g(bh, "DsId"));
                dbom.put("ColorId1", g(bh, "ColorId"));
                dbom.put("_MtrCatagory", g(bl, "MtrCatagory"));
                dbom.put("_UseNum", firstNonNull(g(bl, "NewUseNum"), g(bl, "ItemUseNum"), g(bl, "UseNum")));
                dbomByDsColor.computeIfAbsent(key, k -> new ArrayList<>()).add(dbom);
            }
        }

        // 8. 展开 a + dbom(当 CalLineId IS NULL) → 基础行（含 DsId/ColorId/VdMtrId）
        //    VdMtrId = COALESCE(a.VdMtrId0, dbom.VdMtrId1)
        List<Map<String, Object>> joined = new ArrayList<>();
        for (Map<String, Object> a : aRows) {
            List<Map<String, Object>> dboms;
            if (a.get("CalLineId") != null) {
                dboms = java.util.Collections.singletonList(null);
            } else {
                List<Map<String, Object>> found = dbomByDsColor.get(gs(a, "DsId") + "\u0001" + gs(a, "ColorId"));
                dboms = found == null || found.isEmpty() ? java.util.Collections.singletonList(null) : found;
            }
            for (Map<String, Object> dbom : dboms) {
                String dbomMtrId = dbom == null ? null : gs(dbom, "VdMtrId");
                Object vdMtrId = firstNonNull(a.get("VdMtrId0"), dbomMtrId);
                Map<String, Object> j = new LinkedHashMap<>();
                j.put("a", a);
                j.put("dbom", dbom);
                j.put("DsId0", a.get("DsId"));
                j.put("ColorId0", a.get("ColorId"));
                j.put("OrderNum", a.get("OrderNum"));
                j.put("VdMtrId", vdMtrId);
                joined.add(j);
            }
        }
        if (joined.isEmpty()) {
            return new ArrayList<>();
        }
        // JOIN V_MTR_MtrInfo mtr ON mtr.VdMtrId = VdMtrId AND mtr.IsNeedOutCheck = 1（内连接：无则过滤）
        Set<String> joinedMtrIds = joined.stream()
                .map(r -> s(r.get("VdMtrId")))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, List<Map<String, Object>>> mtrByVdMtr = new HashMap<>();
        for (List<String> chunk : chunks(joinedMtrIds, 500)) {
            for (Map<String, Object> m : SqlRunner.db()
                    .selectList(
                            "SELECT VdMtrId, IsNeedOutCheck, ItemCode, MtrVdShortName, VdMtrCode, VdColorCode, "
                                    + "VdMtrStandard, ItemPrice FROM V_MTR_MtrInfo WHERE VdMtrId IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                Object flag = g(m, "IsNeedOutCheck");
                boolean need = flag != null
                        && ((flag instanceof Number n && n.intValue() == 1) || "1".equals(String.valueOf(flag)));
                if (need) {
                    mtrByVdMtr
                            .computeIfAbsent(gs(m, "VdMtrId"), k -> new ArrayList<>())
                            .add(m);
                }
            }
        }
        List<Map<String, Object>> afterMtr = new ArrayList<>();
        for (Map<String, Object> r : joined) {
            List<Map<String, Object>> ms = mtrByVdMtr.get(s(r.get("VdMtrId")));
            if (ms == null) {
                continue;
            }
            for (Map<String, Object> m : ms) {
                Map<String, Object> row = new LinkedHashMap<>(r);
                row.put("mtr", m);
                afterMtr.add(row);
            }
        }
        if (afterMtr.isEmpty()) {
            return new ArrayList<>();
        }

        // 9. LEFT JOIN DS_BomMtrOutCheck noc（DsId, ColorId, VdMtrId）
        Set<String> afterDsIds = afterMtr.stream()
                .map(r -> s(r.get("DsId0")))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, List<Map<String, Object>>> nocByKey = new HashMap<>();
        for (List<String> chunk : chunks(afterDsIds, 500)) {
            for (Map<String, Object> n : SqlRunner.db()
                    .selectList(
                            "SELECT DsId, ColorId, VdMtrId, IsNeedCheck FROM DS_BomMtrOutCheck WHERE DsId IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray())) {
                if (g(n, "VdMtrId") == null) {
                    continue;
                }
                nocByKey.computeIfAbsent(
                                gs(n, "DsId") + "\u0001" + gs(n, "ColorId") + "\u0001" + gs(n, "VdMtrId"),
                                k -> new ArrayList<>())
                        .add(n);
            }
        }

        // 10. LEFT JOIN PDC_MtrOutCheck moc（DsId, ColorId, RelOrderNum, VdMtrId）
        Map<String, List<MtrOutCheck>> mocByKey = new HashMap<>();
        Set<String> mocOrderNums = afterMtr.stream()
                .map(r -> s(r.get("OrderNum")))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        for (List<String> chunk : chunks(mocOrderNums, 500)) {
            for (MtrOutCheck moc : com.baomidou.mybatisplus.extension.toolkit.SqlHelper.execute(
                    MtrOutCheck.class,
                    b -> b.selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<MtrOutCheck>lambdaQuery()
                            .in(MtrOutCheck::getRelOrderNum, chunk)))) {
                if (moc.getVdMtrId() == null || moc.getDsId() == null || moc.getColorId() == null) {
                    continue;
                }
                mocByKey.computeIfAbsent(
                                moc.getDsId() + "\u0001" + moc.getColorId() + "\u0001" + moc.getRelOrderNum() + "\u0001"
                                        + moc.getVdMtrId(),
                                k -> new ArrayList<>())
                        .add(moc);
            }
        }

        // 11. 最终行组装（每 a × dbom × mtr × noc × moc 组合）
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : afterMtr) {
            @SuppressWarnings("unchecked")
            Map<String, Object> a = (Map<String, Object>) r.get("a");
            Object dbomObj = r.get("dbom");
            Map<String, Object> dbom = dbomObj instanceof Map ? (Map<String, Object>) dbomObj : null;
            Object mtrObj = r.get("mtr");
            Map<String, Object> mtr = mtrObj instanceof Map ? (Map<String, Object>) mtrObj : null;
            String keyBase = s(r.get("DsId0")) + "\u0001" + s(r.get("ColorId0")) + "\u0001" + s(r.get("VdMtrId"));
            String orderNum = gs(a, "OrderNum");
            List<Map<String, Object>> nocs = nocByKey.get(keyBase);
            if (nocs == null || nocs.isEmpty()) {
                nocs = java.util.Collections.singletonList(null);
            }
            List<MtrOutCheck> mocs = mocByKey.get(keyBase + "\u0001" + orderNum);
            if (mocs == null || mocs.isEmpty()) {
                mocs = java.util.Collections.singletonList(null);
            }
            for (Map<String, Object> noc : nocs) {
                for (MtrOutCheck moc : mocs) {
                    Object mtrType = firstNonNull(a.get("MtrType"), dbom == null ? null : g(dbom, "_MtrCatagory"));
                    Object unitPrice = firstNonNull(
                            a.get("_UnitPrice"), dbom == null ? null : null, mtr == null ? null : g(mtr, "ItemPrice"));
                    Object unitQty = firstNonNull(a.get("_UnitQty"), dbom == null ? null : g(dbom, "_UseNum"));
                    String dataSource =
                            a.get("CalLineId") != null ? "成本" : (dbom != null && g(dbom, "DsId1") != null ? "BOM" : "");
                    Object needCheck = noc == null ? null : g(noc, "IsNeedCheck");
                    String isNeedCheckText = needCheck != null
                                    && ((needCheck instanceof Number n && n.intValue() == 1)
                                            || "1".equals(String.valueOf(needCheck)))
                            ? "是"
                            : "否";
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("OrderNum", a.get("OrderNum"));
                    row.put("OrderCategory", a.get("OrderCategory"));
                    row.put("OrderStatus", a.get("OrderStatus"));
                    row.put("OrderStatusText", a.get("OrderStatusText"));
                    row.put("ItemSpu", a.get("ItemSpu"));
                    row.put("ItemSkc", a.get("ItemSkc"));
                    row.put("ColorFullName", a.get("ColorFullName"));
                    row.put("VdId", a.get("VdId"));
                    row.put("VdShortName", a.get("VdShortName"));
                    row.put("PoQty", a.get("PoQty"));
                    row.put("ItemCode", mtr == null ? null : g(mtr, "ItemCode"));
                    row.put("MtrVdShortName", mtr == null ? null : g(mtr, "MtrVdShortName"));
                    row.put("VdMtrCode", mtr == null ? null : g(mtr, "VdMtrCode"));
                    row.put("VdColorCode", mtr == null ? null : g(mtr, "VdColorCode"));
                    row.put("VdMtrStandard", mtr == null ? null : g(mtr, "VdMtrStandard"));
                    row.put("mtrCategory", mtrType);
                    row.put("UnitPrice", unitPrice);
                    row.put("UnitQty", unitQty);
                    row.put("DataSource", dataSource);
                    row.put("CreateStatus", moc == null ? "待新建" : "已新建");
                    row.put("IsNeedCheckText", isNeedCheckText);
                    row.put("mocId", moc == null ? null : moc.getId());
                    row.put("ToCheckStatus", moc == null ? null : moc.getToCheckStatus());
                    row.put("ToCheckUser", moc == null ? null : moc.getToCheckUser());
                    row.put("ToCheckDate", moc == null ? null : moc.getToCheckDate());
                    row.put("ReceiveDate", moc == null ? null : moc.getReceiveDate());
                    row.put("RptNum", moc == null ? null : moc.getRptNum());
                    row.put("CheckEnt", moc == null ? null : moc.getCheckEnt());
                    row.put("IngredientResult", moc == null ? null : moc.getIngredientResult());
                    row.put("PhResult", moc == null ? null : moc.getPhResult());
                    row.put("HchoResult", moc == null ? null : moc.getHchoResult());
                    // 过滤
                    if (keywordFilter && !isBlank(keyword)) {
                        String kw = keyword;
                        if (!(nvl(gs(row, "OrderNum")).contains(kw)
                                || nvl(gs(row, "ItemSkc")).contains(kw))) {
                            continue;
                        }
                    }
                    if (onlyUnchecked && row.get("mocId") != null) {
                        continue;
                    }
                    out.add(row);
                }
            }
        }
        // ORDER BY OrderNum DESC, ItemSkc
        out.sort(Comparator.comparing(
                        (Map<String, Object> r) -> gs(r, "OrderNum"), Comparator.nullsFirst(Comparator.reverseOrder()))
                .thenComparing(r -> gs(r, "ItemSkc"), Comparator.nullsLast(String::compareTo)));
        return out;
    }

    /**
     * 待送检清单（分页由调用方用 LIMIT/OFFSET 控制）。
     *
     * @param poBeginDate  下单日期起（可空）
     * @param poEndDate    下单日期止（可空，不含）
     * @param keyword      制单号/款号模糊（可空）
     * @param onlyUnchecked true=仅未登记（moc.Id IS NULL）
     */
    default List<Map<String, Object>> selectRegList(
            @Param("poBeginDate") String poBeginDate,
            @Param("poEndDate") String poEndDate,
            @Param("keyword") String keyword,
            @Param("onlyUnchecked") boolean onlyUnchecked,
            @Param("limit") int limit,
            @Param("offset") int offset) {
        List<Map<String, Object>> rows = buildRegRows(poBeginDate, poEndDate, true, keyword, onlyUnchecked, false);
        if (limit < 0) {
            return rows;
        }
        int from = Math.max(offset, 0);
        if (from >= rows.size()) {
            return new ArrayList<>();
        }
        int to = Math.min(rows.size(), from + limit);
        return new ArrayList<>(rows.subList(from, to));
    }

    /** 待送检清单总数（与列表同条件） */
    default long countReg(
            @Param("poBeginDate") String poBeginDate,
            @Param("poEndDate") String poEndDate,
            @Param("keyword") String keyword,
            @Param("onlyUnchecked") boolean onlyUnchecked) {
        return buildRegRows(poBeginDate, poEndDate, true, keyword, onlyUnchecked, true)
                .size();
    }
}
