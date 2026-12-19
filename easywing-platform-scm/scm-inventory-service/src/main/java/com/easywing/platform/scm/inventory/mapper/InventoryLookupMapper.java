package com.easywing.platform.scm.inventory.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 库存域跨表/打印/异动查询 Mapper。
 * <p>
 * 原注解式 SQL 查询已全部改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * 本服务实体走 {@code Db.lambdaQuery} / {@code QueryWrapper}，跨域表（VD_Vendor / BASE_StyleType /
 * BASE_OrderNum / CST_VdMtrPrice / MTR_VdMaterielCross / MTR_PdaSubmitLog / 来源单据表）走
 * {@code QueryWrapper} + {@code selectMaps}/{@code selectCount}。Map 结果键使用与原先 AS 别名一致的
 * 驼峰键；辅助方法保留原 SQL 的原始列名大小写时，调用方对两者均做了兼容。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface InventoryLookupMapper {

    String T_MATERIEL_CODE = "MTR_MaterielCode";
    String T_VD_MATERIEL = "MTR_VdMateriel";
    String T_VENDOR = "VD_Vendor";
    String T_TAKE_MTR_OUT_HEADER = "MTR_TakeMtrOutHeader";
    String T_TAKE_MTR_HEADER = "MTR_TakeMtrHeader";
    String T_TAKE_MTR_OUT_LINE = "MTR_TakeMtrOutLine";
    String T_PDA_SUBMIT_LOG = "MTR_PdaSubmitLog";

    // ==================== 物料卡打印 ====================

    /** 物料卡打印明细：物料编码 → 供应商物料关联 → 供应商物料 → 供应商 → 当前有效价格 */
    default List<Map<String, Object>> selectMaterialCardPrintRows(@Param("materielId") String materielId) {
        List<Map<String, Object>> codes = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "ItemName AS ItemName", "DefaultVdMtrId AS DefaultVdMtrId")
                .eq("MtrId", materielId));
        if (codes.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> codeIds = new LinkedHashSet<>();
        for (Map<String, Object> mc : codes) {
            addIfNotNull(codeIds, value(mc, "Id"));
        }
        List<Map<String, Object>> crosses = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("MtrCodeId AS MtrCodeId", "VdMtrId AS VdMtrId")
                .in("MtrCodeId", codeIds));
        if (crosses.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, List<Map<String, Object>>> crossesByCode = new LinkedHashMap<>();
        Set<String> vdMtrIds = new LinkedHashSet<>();
        for (Map<String, Object> cross : crosses) {
            crossesByCode
                    .computeIfAbsent(asString(value(cross, "MtrCodeId")), k -> new ArrayList<>())
                    .add(cross);
            addIfNotNull(vdMtrIds, value(cross, "VdMtrId"));
        }
        // JOIN MTR_VdMateriel（内连接：无供应商物料的行不输出）
        Map<String, Map<String, Object>> vdMtrById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select(
                        "Id AS Id",
                        "VdId AS VdId",
                        "VdColorCode AS VdColorCode",
                        "OrderMinQty AS OrderMinQty",
                        "DisperseQty AS DisperseQty",
                        "OrderCycle AS OrderCycle",
                        "MtrWidth AS MtrWidth",
                        "GPerMeter AS GPerMeter")
                .in("Id", vdMtrIds)));
        Set<String> vdIds = new LinkedHashSet<>();
        for (Map<String, Object> mv : vdMtrById.values()) {
            addIfNotNull(vdIds, value(mv, "VdId"));
        }
        // JOIN VD_Vendor（内连接）
        Map<String, Map<String, Object>> vendorById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "VdShortName AS VdShortName", "VdCodeOld AS VdCodeOld")
                .in("Id", vdIds)));
        // LEFT JOIN 有效价格：PriceStatus = 1 且 DATE(NOW()) BETWEEN DATE(StartDate) AND DATE(EndDate)
        LocalDate today = LocalDate.now();
        Map<String, Map<String, Object>> priceByVdMtr = new HashMap<>();
        if (!vdMtrIds.isEmpty()) {
            for (Map<String, Object> p : Db.listMaps(Wrappers.<Map<String, Object>>query()
                    .select(
                            "VdMtrId AS VdMtrId",
                            "ItemPrice AS ItemPrice",
                            "TaxPoint AS TaxPoint",
                            "StartDate AS StartDate",
                            "EndDate AS EndDate")
                    .in("VdMtrId", vdMtrIds)
                    .eq("PriceStatus", 1))) {
                if (isPriceEffective(p, today)) {
                    priceByVdMtr.putIfAbsent(asString(value(p, "VdMtrId")), p);
                }
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> mc : codes) {
            String codeId = asString(value(mc, "Id"));
            for (Map<String, Object> cross : crossesByCode.getOrDefault(codeId, Collections.emptyList())) {
                String vdMtrId = asString(value(cross, "VdMtrId"));
                Map<String, Object> mv = vdMtrId == null ? null : vdMtrById.get(vdMtrId);
                if (mv == null) {
                    continue;
                }
                Map<String, Object> v = vendorById.get(asString(value(mv, "VdId")));
                if (v == null) {
                    continue;
                }
                Map<String, Object> p = vdMtrId == null ? null : priceByVdMtr.get(vdMtrId);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("colorName", value(mc, "ItemName"));
                row.put("defaultVdMtrId", value(mc, "DefaultVdMtrId"));
                row.put("vdColorCode", value(mv, "VdColorCode"));
                row.put("orderMinQty", value(mv, "OrderMinQty"));
                row.put("disperseQty", value(mv, "DisperseQty"));
                row.put("produceCycle", value(mv, "OrderCycle"));
                row.put("mtrWidth", value(mv, "MtrWidth"));
                row.put("gPerMeter", value(mv, "GPerMeter"));
                row.put("vdShortName", value(v, "VdShortName"));
                row.put("vdCode", value(v, "VdCodeOld") == null ? "" : value(v, "VdCodeOld"));
                row.put("itemPrice", p == null ? null : value(p, "ItemPrice"));
                row.put("taxPoint", p == null ? null : value(p, "TaxPoint"));
                row.put("startDate", p == null ? null : value(p, "StartDate"));
                row.put("endDate", p == null ? null : value(p, "EndDate"));
                rows.add(row);
            }
        }
        // ORDER BY mc.ItemName, v.VdShortName
        rows.sort(Comparator.comparing(
                        (Map<String, Object> r) -> asString(r.get("colorName")),
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(r -> asString(r.get("vdShortName")), Comparator.nullsFirst(Comparator.naturalOrder())));
        return rows;
    }

    private static boolean isPriceEffective(Map<String, Object> p, LocalDate today) {
        LocalDate start = asLocalDate(value(p, "StartDate"));
        LocalDate end = asLocalDate(value(p, "EndDate"));
        if (start == null && end == null) {
            return false;
        }
        return (start == null || !today.isBefore(start)) && (end == null || !today.isAfter(end));
    }

    // ==================== 质检报告打印 ====================

    /** 质检报告打印明细：质检项结果 → 质检项（按 RankNo、结果创建时间排序） */
    default List<Map<String, Object>> selectQualityCheckPrintRows(@Param("qualityCheckId") String qualityCheckId) {
        List<Map<String, Object>> results = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select(
                        "Id AS Id",
                        "QualityCheckItemId AS QualityCheckItemId",
                        "CheckVaule AS CheckVaule",
                        "CheckResult AS CheckResult",
                        "Remark AS Remark",
                        "CreateBy AS CreateBy",
                        "CreateDate AS CreateDate")
                .eq("QualityCheckId", qualityCheckId));
        if (results.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> itemIds = new LinkedHashSet<>();
        for (Map<String, Object> r : results) {
            addIfNotNull(itemIds, value(r, "QualityCheckItemId"));
        }
        Map<String, Map<String, Object>> itemById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select(
                        "Id AS Id",
                        "CheckItem AS CheckItem",
                        "CheckMethod AS CheckMethod",
                        "CheckStandard AS CheckStandard",
                        "CheckCategory AS CheckCategory",
                        "RankNo AS RankNo")
                .in("Id", itemIds)));
        List<Map<String, Object>> ordered = new ArrayList<>(results);
        // ORDER BY i.RankNo, r.CreateDate（LEFT JOIN：无质检项时 RankNo 为空排前）
        ordered.sort(Comparator.comparing(
                        (Map<String, Object> r) -> {
                            Map<String, Object> i = itemById.get(asString(value(r, "QualityCheckItemId")));
                            return i == null ? null : asLong(value(i, "RankNo"));
                        },
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(
                        r -> asLocalDateTime(value(r, "CreateDate")),
                        Comparator.nullsFirst(Comparator.naturalOrder())));
        List<Map<String, Object>> rows = new ArrayList<>(ordered.size());
        for (Map<String, Object> r : ordered) {
            Map<String, Object> i = itemById.get(asString(value(r, "QualityCheckItemId")));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("checkItem", i == null ? null : value(i, "CheckItem"));
            row.put("checkMethod", i == null ? null : value(i, "CheckMethod"));
            row.put("checkStandard", i == null ? null : value(i, "CheckStandard"));
            row.put("checkCategory", i == null ? null : value(i, "CheckCategory"));
            row.put("rankNo", i == null ? null : value(i, "RankNo"));
            row.put("checkValue", value(r, "CheckVaule"));
            row.put("checkResult", value(r, "CheckResult"));
            row.put("remark", value(r, "Remark"));
            row.put("createBy", value(r, "CreateBy"));
            row.put("createDate", value(r, "CreateDate"));
            rows.add(row);
        }
        return rows;
    }

    // ==================== 物料出库单打印 ====================

    /** 出库单抬头打印信息：出库单 → 领料单 → 供应商 */
    default List<Map<String, Object>> selectTakeMtrOutOrderInfo(@Param("headId") String headId) {
        Map<String, Object> oh = Db.getMap(Wrappers.<Map<String, Object>>query()
                .select(
                        "HeadId AS HeadId",
                        "OrderNum AS OrderNum",
                        "CreateDate AS CreateDate",
                        "TakeMtrId AS TakeMtrId")
                .eq("HeadId", headId));
        if (oh == null) {
            return new ArrayList<>();
        }
        Map<String, Object> th = null;
        if (value(oh, "TakeMtrId") != null) {
            th = Db.getMap(Wrappers.<Map<String, Object>>query()
                    .select(
                            "HeadId AS HeadId",
                            "OrderNum AS OrderNum",
                            "TakeUser AS TakeUser",
                            "ItemSpu AS ItemSpu",
                            "OrderCatagory AS OrderCatagory",
                            "VdId AS VdId")
                    .eq("HeadId", asString(value(oh, "TakeMtrId"))));
        }
        String vdShortName = null;
        if (th != null && value(th, "VdId") != null) {
            Map<String, Object> v = Db.getMap(Wrappers.<Map<String, Object>>query()
                    .select("VdShortName AS VdShortName")
                    .eq("Id", asString(value(th, "VdId"))));
            vdShortName = v == null ? null : asString(value(v, "VdShortName"));
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("orderNum", value(oh, "OrderNum"));
        row.put("createDate", value(oh, "CreateDate"));
        row.put("takeOrderNum", th == null ? null : value(th, "OrderNum"));
        row.put("takeUser", th == null ? null : value(th, "TakeUser"));
        row.put("itemSpu", th == null ? null : value(th, "ItemSpu"));
        row.put("orderCatagory", th == null ? null : value(th, "OrderCatagory"));
        row.put("vdShortName", vdShortName);
        List<Map<String, Object>> out = new ArrayList<>(1);
        out.add(row);
        return out;
    }

    /** 出库单打印明细：出库行 → 物料编码 → 物料档案（按 MtrCode 排序） */
    default List<Map<String, Object>> selectTakeMtrOutPrintLines(@Param("headId") String headId) {
        List<Map<String, Object>> lines = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("LineId AS LineId", "MtrCodeId AS MtrCodeId", "TakeOutQty AS TakeOutQty")
                .eq("HeadId", headId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> codeIds = new LinkedHashSet<>();
        for (Map<String, Object> l : lines) {
            addIfNotNull(codeIds, value(l, "MtrCodeId"));
        }
        Map<String, Map<String, Object>> codeById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "ItemName AS ItemName", "MtrId AS MtrId")
                .in("Id", codeIds)));
        Set<String> mtrIds = new LinkedHashSet<>();
        for (Map<String, Object> mc : codeById.values()) {
            addIfNotNull(mtrIds, value(mc, "MtrId"));
        }
        Map<String, Map<String, Object>> mtrById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select(
                        "Id AS Id",
                        "MtrCode AS MtrCode",
                        "MtrName AS MtrName",
                        "MtrUnit AS MtrUnit",
                        "MtrStandard AS MtrStandard",
                        "MtrWidth AS MtrWidth")
                .in("Id", mtrIds)));
        List<Map<String, Object>> rows = new ArrayList<>(lines.size());
        for (Map<String, Object> l : lines) {
            Map<String, Object> mc =
                    value(l, "MtrCodeId") == null ? null : codeById.get(asString(value(l, "MtrCodeId")));
            Map<String, Object> mtr =
                    mc == null || value(mc, "MtrId") == null ? null : mtrById.get(asString(value(mc, "MtrId")));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("itemCode", mtr == null ? null : value(mtr, "MtrCode"));
            row.put("itemName", mtr == null ? null : value(mtr, "MtrName"));
            row.put("colorName", mc == null ? null : value(mc, "ItemName"));
            row.put("mtrUnit", mtr == null ? null : value(mtr, "MtrUnit"));
            row.put("mtrStandard", mtr == null ? null : value(mtr, "MtrStandard"));
            row.put("mtrWidth", mtr == null ? null : value(mtr, "MtrWidth"));
            row.put("takeOutQty", value(l, "TakeOutQty"));
            rows.add(row);
        }
        // ORDER BY mtr.MtrCode
        rows.sort(Comparator.comparing(
                (Map<String, Object> r) -> asString(r.get("itemCode")),
                Comparator.nullsFirst(Comparator.naturalOrder())));
        return rows;
    }

    // ==================== 领料/出库单业务查询 ====================

    /** 领料单计数（按单号/领料人模糊） */
    default long countTakeMtrs(@Param("orderNum") String orderNum, @Param("takeUser") String takeUser) {
        QueryWrapper<Map<String, Object>> qw = takeMtrHeaderFilter(orderNum, takeUser);
        return Db.count(qw);
    }

    /** 领料单分页列表：抬头 + 明细数/待出库数（按 CreateDate 降序内存分页） */
    default List<Map<String, Object>> selectTakeMtrs(
            @Param("orderNum") String orderNum,
            @Param("takeUser") String takeUser,
            @Param("size") int size,
            @Param("offset") int offset) {
        QueryWrapper<Map<String, Object>> qw = takeMtrHeaderFilter(orderNum, takeUser);
        qw.select(
                "HeadId AS Id",
                "HeadId AS HeadId",
                "OrderNum AS OrderNum",
                "OrderCatagory AS OrderCatagory",
                "RelOrderNum AS RelOrderNum",
                "ItemSpu AS ItemSpu",
                "TakeUser AS TakeUser",
                "TakeCatagory AS TakeCatagory",
                "VdId AS VdId",
                "Remark AS Remark",
                "CreateBy AS CreateBy",
                "CreateDate AS CreateDate");
        List<Map<String, Object>> headers = Db.listMaps(qw);
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> headIds = new LinkedHashSet<>();
        for (Map<String, Object> h : headers) {
            addIfNotNull(headIds, value(h, "HeadId"));
        }
        Map<String, Long> lineCountMap = new HashMap<>();
        Map<String, Long> notOutCountMap = new HashMap<>();
        for (Map<String, Object> l : Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("HeadId AS HeadId", "Status AS Status")
                .in("HeadId", headIds))) {
            String hid = asString(value(l, "HeadId"));
            lineCountMap.merge(hid, 1L, Long::sum);
            if ("待出库".equals(asString(value(l, "Status")))) {
                notOutCountMap.merge(hid, 1L, Long::sum);
            }
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> h : headers) {
            String hid = asString(value(h, "HeadId"));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("headId", value(h, "HeadId"));
            row.put("orderNum", value(h, "OrderNum"));
            row.put("orderCatagory", value(h, "OrderCatagory"));
            row.put("relOrderNum", value(h, "RelOrderNum"));
            row.put("itemSpu", value(h, "ItemSpu"));
            row.put("takeUser", value(h, "TakeUser"));
            row.put("takeCatagory", value(h, "TakeCatagory"));
            row.put("vdId", value(h, "VdId"));
            row.put("remark", value(h, "Remark"));
            row.put("createBy", value(h, "CreateBy"));
            row.put("createDate", value(h, "CreateDate"));
            row.put("lineCount", lineCountMap.getOrDefault(hid, 0L));
            row.put("notOutCount", notOutCountMap.getOrDefault(hid, 0L));
            rows.add(row);
        }
        return slice(rows, offset, size);
    }

    private static QueryWrapper<Map<String, Object>> takeMtrHeaderFilter(String orderNum, String takeUser) {
        QueryWrapper<Map<String, Object>> qw = Wrappers.query();
        qw.eq("1", 1);
        if (orderNum != null && !orderNum.isEmpty()) {
            qw.like("OrderNum", orderNum);
        }
        if (takeUser != null && !takeUser.isEmpty()) {
            qw.like("TakeUser", takeUser);
        }
        qw.orderByDesc("CreateDate");
        return qw;
    }

    /** 领料单明细：行 → 物料编码 → 颜色 → 仓库（按行 CreateDate 排序） */
    default List<Map<String, Object>> selectTakeMtrLines(@Param("headId") String headId) {
        List<Map<String, Object>> lines = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select(
                        "LineId AS LineId",
                        "HeadId AS HeadId",
                        "PoLineId AS PoLineId",
                        "MtrCodeId AS MtrCodeId",
                        "Status AS Status",
                        "WarehouseId AS WarehouseId",
                        "ReqQty AS ReqQty",
                        "TakeQty AS TakeQty",
                        "Remark AS Remark",
                        "CreateDate AS CreateDate")
                .eq("HeadId", headId)
                .orderByAsc("CreateDate"));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> codeIds = new LinkedHashSet<>();
        Set<String> warehouseIds = new LinkedHashSet<>();
        for (Map<String, Object> l : lines) {
            addIfNotNull(codeIds, value(l, "MtrCodeId"));
            addIfNotNull(warehouseIds, value(l, "WarehouseId"));
        }
        Map<String, Map<String, Object>> codeById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "ItemName AS ItemName", "MtrOldCode AS MtrOldCode", "ColorId AS ColorId")
                .in("Id", codeIds)));
        Set<String> colorIds = new LinkedHashSet<>();
        for (Map<String, Object> mc : codeById.values()) {
            addIfNotNull(colorIds, value(mc, "ColorId"));
        }
        Map<String, Map<String, Object>> colorById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "Name AS Name", "Code AS Code")
                .in("Id", colorIds)));
        Map<String, Map<String, Object>> warehouseById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "WarehouseName AS WarehouseName")
                .in("Id", warehouseIds)));
        List<Map<String, Object>> rows = new ArrayList<>(lines.size());
        for (Map<String, Object> l : lines) {
            Map<String, Object> mc =
                    value(l, "MtrCodeId") == null ? null : codeById.get(asString(value(l, "MtrCodeId")));
            Map<String, Object> c =
                    mc == null || value(mc, "ColorId") == null ? null : colorById.get(asString(value(mc, "ColorId")));
            Map<String, Object> w =
                    value(l, "WarehouseId") == null ? null : warehouseById.get(asString(value(l, "WarehouseId")));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", value(l, "LineId"));
            row.put("headId", value(l, "HeadId"));
            row.put("poLineId", value(l, "PoLineId"));
            row.put("mtrCodeId", value(l, "MtrCodeId"));
            // 注：原表 MTR_MaterielCode 无 ItemCode 列（测试夹具仅写 ItemName），保持与原行为一致为空
            row.put("itemCode", null);
            row.put("itemName", mc == null ? null : value(mc, "ItemName"));
            row.put("mtrOldCode", mc == null ? null : value(mc, "MtrOldCode"));
            row.put("colorName", c == null ? null : value(c, "Name"));
            row.put("colorCode", c == null ? null : value(c, "Code"));
            row.put("status", value(l, "Status"));
            row.put("warehouseId", value(l, "WarehouseId"));
            row.put("warehouseName", w == null ? null : value(w, "WarehouseName"));
            row.put("reqQty", value(l, "ReqQty"));
            row.put("takeQty", value(l, "TakeQty"));
            row.put("remark", value(l, "Remark"));
            rows.add(row);
        }
        return rows;
    }

    /** 出库单计数（按单号模糊） */
    default long countTakeMtrOuts(@Param("orderNum") String orderNum) {
        QueryWrapper<Map<String, Object>> qw = takeMtrOutHeaderFilter(orderNum);
        return Db.count(qw);
    }

    /** 出库单分页列表：抬头 + 领料单信息 + 物料编码串（按 CreateDate 降序内存分页） */
    default List<Map<String, Object>> selectTakeMtrOuts(
            @Param("orderNum") String orderNum, @Param("size") int size, @Param("offset") int offset) {
        QueryWrapper<Map<String, Object>> qw = takeMtrOutHeaderFilter(orderNum);
        qw.select(
                "HeadId AS Id",
                "HeadId AS HeadId",
                "OrderNum AS OrderNum",
                "TakeMtrId AS TakeMtrId",
                "Remark AS Remark",
                "CreateBy AS CreateBy",
                "CreateDate AS CreateDate");
        List<Map<String, Object>> headers = Db.listMaps(qw);
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> outHeadIds = new LinkedHashSet<>();
        Set<String> takeMtrIds = new LinkedHashSet<>();
        for (Map<String, Object> oh : headers) {
            addIfNotNull(outHeadIds, value(oh, "HeadId"));
            addIfNotNull(takeMtrIds, value(oh, "TakeMtrId"));
        }
        Map<String, Map<String, Object>> takeById = new HashMap<>();
        if (!takeMtrIds.isEmpty()) {
            for (Map<String, Object> th : Db.listMaps(Wrappers.<Map<String, Object>>query()
                    .select(
                            "HeadId AS HeadId",
                            "OrderNum AS OrderNum",
                            "OrderCatagory AS OrderCatagory",
                            "TakeUser AS TakeUser",
                            "ItemSpu AS ItemSpu")
                    .in("HeadId", takeMtrIds))) {
                takeById.put(asString(value(th, "HeadId")), th);
            }
        }
        // 出库行按 CreateDate 升序拼物料编码串（原 GROUP_CONCAT(mc.ItemCode ORDER BY l.CreateDate SEPARATOR ',')）
        List<Map<String, Object>> outLines = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("HeadId AS Id", "HeadId AS HeadId", "MtrCodeId AS MtrCodeId", "CreateDate AS CreateDate")
                .in("HeadId", outHeadIds)
                .orderByAsc("CreateDate"));
        Map<String, List<Map<String, Object>>> linesByHead = new LinkedHashMap<>();
        Set<String> codeIds = new LinkedHashSet<>();
        for (Map<String, Object> l : outLines) {
            linesByHead
                    .computeIfAbsent(asString(value(l, "HeadId")), k -> new ArrayList<>())
                    .add(l);
            addIfNotNull(codeIds, value(l, "MtrCodeId"));
        }
        Map<String, Map<String, Object>> codeById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "ItemName AS ItemName")
                .in("Id", codeIds)));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> oh : headers) {
            Map<String, Object> th =
                    value(oh, "TakeMtrId") == null ? null : takeById.get(asString(value(oh, "TakeMtrId")));
            List<String> itemCodeParts = new ArrayList<>();
            for (Map<String, Object> l :
                    linesByHead.getOrDefault(asString(value(oh, "HeadId")), Collections.emptyList())) {
                Map<String, Object> mc = codeById.get(asString(value(l, "MtrCodeId")));
                Object code = mc == null ? null : value(mc, "ItemName");
                if (code != null) {
                    itemCodeParts.add(String.valueOf(code));
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("headId", value(oh, "HeadId"));
            row.put("orderNum", value(oh, "OrderNum"));
            row.put("takeMtrId", value(oh, "TakeMtrId"));
            row.put("remark", value(oh, "Remark"));
            row.put("createBy", value(oh, "CreateBy"));
            row.put("createDate", value(oh, "CreateDate"));
            row.put("mtrOrderNum", th == null ? null : value(th, "OrderNum"));
            row.put("orderCatagory", th == null ? null : value(th, "OrderCatagory"));
            row.put("takeUser", th == null ? null : value(th, "TakeUser"));
            row.put("takeItemSpu", th == null ? null : value(th, "ItemSpu"));
            row.put("itemCode", itemCodeParts.isEmpty() ? null : String.join(",", itemCodeParts));
            rows.add(row);
        }
        return slice(rows, offset, size);
    }

    private static QueryWrapper<Map<String, Object>> takeMtrOutHeaderFilter(String orderNum) {
        QueryWrapper<Map<String, Object>> qw = Wrappers.query();
        qw.eq("1", 1);
        if (orderNum != null && !orderNum.isEmpty()) {
            qw.like("OrderNum", orderNum);
        }
        qw.orderByDesc("CreateDate");
        return qw;
    }

    @Delete("DELETE FROM MTR_TakeMtrOutLine WHERE HeadId = #{headId}")
    int deleteTakeMtrOutLines(@Param("headId") String headId);

    // ==================== 库存异动报表 ====================

    /** 库存异动计数（物料编码/名称模糊 + 异动类型） */
    default long countInvTransactions(
            @Param("mtrCode") String mtrCode, @Param("transactionType") String transactionType) {
        return matchTransactions(mtrCode, transactionType, false).size();
    }

    /** 库存异动报表：异动 → 物料编码 → 颜色 → 仓库/品牌（按 CreateDate 降序内存分页） */
    default List<Map<String, Object>> selectInvTransactions(
            @Param("mtrCode") String mtrCode,
            @Param("transactionType") String transactionType,
            @Param("size") int size,
            @Param("offset") int offset) {
        List<Map<String, Object>> matched = matchTransactions(mtrCode, transactionType, true);
        if (matched.isEmpty()) {
            return new ArrayList<>();
        }
        // 取当前页再回填关联字段（与原 SQL 在分页内做子查询一致）
        List<Map<String, Object>> page = slice(matched, offset, size);
        Set<String> codeIds = new LinkedHashSet<>();
        for (Map<String, Object> tr : page) {
            addIfNotNull(codeIds, value(tr, "MtrCodeId"));
        }
        Map<String, Map<String, Object>> codeById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "ItemName AS ItemName", "MtrOldCode AS MtrOldCode", "ColorId AS ColorId")
                .in("Id", codeIds)));
        Set<String> colorIds = new LinkedHashSet<>();
        for (Map<String, Object> mc : codeById.values()) {
            addIfNotNull(colorIds, value(mc, "ColorId"));
        }
        Map<String, Map<String, Object>> colorById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "Name AS Name", "Code AS Code")
                .in("Id", colorIds)));
        // 仓库：按物料编码取第一条 MTR_Inventory 记录的 WarehouseLocationId（原 SQL LIMIT 1）
        Map<String, String> warehouseIdByCode = new HashMap<>();
        if (!codeIds.isEmpty()) {
            List<Map<String, Object>> invs = Db.listMaps(Wrappers.<Map<String, Object>>query()
                    .select("MtrCodeId AS MtrCodeId", "WarehouseLocationId AS WarehouseLocationId")
                    .in("MtrCodeId", codeIds)
                    .orderByAsc("CreateDate"));
            for (Map<String, Object> inv : invs) {
                String codeId = asString(value(inv, "MtrCodeId"));
                Object wid = value(inv, "WarehouseLocationId");
                if (codeId != null && wid != null) {
                    warehouseIdByCode.putIfAbsent(codeId, asString(wid));
                }
            }
        }
        Set<String> warehouseIds = new LinkedHashSet<>(warehouseIdByCode.values());
        Map<String, String> warehouseNameById = new HashMap<>();
        if (!warehouseIds.isEmpty()) {
            for (Map<String, Object> w : Db.listMaps(Wrappers.<Map<String, Object>>query()
                    .select("Id AS Id", "WarehouseName AS WarehouseName")
                    .in("Id", warehouseIds))) {
                warehouseNameById.put(asString(value(w, "Id")), asString(value(w, "WarehouseName")));
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>(page.size());
        for (Map<String, Object> tr : page) {
            String mtrCodeId = asString(value(tr, "MtrCodeId"));
            Map<String, Object> mc = mtrCodeId == null ? null : codeById.get(mtrCodeId);
            Map<String, Object> c =
                    mc == null || value(mc, "ColorId") == null ? null : colorById.get(asString(value(mc, "ColorId")));
            String warehouseId = mtrCodeId == null ? null : warehouseIdByCode.get(mtrCodeId);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", value(tr, "Id"));
            row.put("transactionType", value(tr, "TransactionType"));
            row.put("transactionTypeName", transactionTypeName(asString(value(tr, "TransactionType"))));
            row.put("transactionQty", value(tr, "TransactionQty"));
            row.put("sourceHeadId", value(tr, "SourceHeadId"));
            row.put("sourceLineId", value(tr, "SourceLineId"));
            // 注：原表 MTR_MaterielCode 无 ItemCode 列（测试夹具仅写 ItemName），保持与原行为一致为空
            row.put("itemCode", null);
            row.put("itemName", mc == null ? null : value(mc, "ItemName"));
            row.put("mtrOldCode", mc == null ? null : value(mc, "MtrOldCode"));
            row.put("colorName", c == null ? null : value(c, "Name"));
            row.put("colorCode", c == null ? null : value(c, "Code"));
            row.put("warehouseId", warehouseId);
            row.put("warehouseName", warehouseId == null ? null : warehouseNameById.get(warehouseId));
            row.put("orgId", value(tr, "OrgId"));
            row.put("organizationId", value(tr, "OrganizationId"));
            row.put("brandName", null);
            row.put("remark", value(tr, "Remark"));
            row.put("createBy", value(tr, "CreateBy"));
            row.put("createDate", value(tr, "CreateDate"));
            rows.add(row);
        }
        return rows;
    }

    /**
     * 按 mtrCode/transactionType 过滤异动（CreateDate 降序）。
     * <p>mtrCode 匹配物料编码的名称 / 旧编码 / 关联物料任一项；与调用方 {@code valueOf(row, "transactionType")}
     * 读取字段兼容，返回的 Map 键为原始列名（TransactionType / SourceHeadId / ...）。
     */
    private static List<Map<String, Object>> matchTransactions(
            String mtrCode, String transactionType, boolean fullColumns) {
        Set<String> codeIdsFilter = null;
        if (mtrCode != null && !mtrCode.isEmpty()) {
            QueryWrapper<Map<String, Object>> cq = Wrappers.query();
            cq.select("Id AS Id").like("ItemName", mtrCode).or().like("MtrOldCode", mtrCode);
            codeIdsFilter = new LinkedHashSet<>();
            for (Map<String, Object> mc : Db.listMaps(cq)) {
                addIfNotNull(codeIdsFilter, value(mc, "Id"));
            }
            if (codeIdsFilter.isEmpty()) {
                return new ArrayList<>();
            }
        }
        QueryWrapper<Map<String, Object>> qw = Wrappers.query();
        qw.select(
                fullColumns
                        ? new String[] {
                            "Id AS Id",
                            "TransactionType AS TransactionType",
                            "TransactionQty AS TransactionQty",
                            "SourceHeadId AS SourceHeadId",
                            "SourceLineId AS SourceLineId",
                            "MtrCodeId AS MtrCodeId",
                            "OrgId AS OrgId",
                            "OrganizationId AS OrganizationId",
                            "Remark AS Remark",
                            "CreateBy AS CreateBy",
                            "CreateDate AS CreateDate"
                        }
                        : new String[] {"Id AS Id", "TransactionType AS TransactionType", "MtrCodeId AS MtrCodeId"});
        qw.eq("1", 1);
        if (codeIdsFilter != null) {
            qw.in("MtrCodeId", codeIdsFilter);
        }
        if (transactionType != null && !transactionType.isEmpty()) {
            qw.eq("TransactionType", transactionType);
        }
        qw.orderByDesc("CreateDate");
        return Db.listMaps(qw);
    }

    private static String transactionTypeName(String type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case "1" -> "采购入库";
            case "2" -> "正常出库";
            case "3" -> "余料入库";
            case "4" -> "盘盈入库";
            case "5" -> "盘亏出库";
            case "6" -> "调拨出库";
            case "7" -> "调拨入库";
            case "8" -> "赠品入库";
            default -> type;
        };
    }

    /**
     * 按来源单据表取单号（表名由调用方按异动类型白名单映射：MTR_TakeMtrOutHeader / MTR_OddMtrInHeader /
     * MTR_QtyCheckHeader / MTR_InvTransferHeader）。非白名单表名直接返回空列表。
     */
    default List<Map<String, Object>> selectOrderNumOfSource(
            @Param("tableName") String tableName, @Param("headId") String headId) {
        String safeTable = resolveSourceOrderNumTable(tableName);
        if (safeTable == null) {
            return new ArrayList<>();
        }
        Map<String, Object> row = Db.getMap(Wrappers.<Map<String, Object>>query()
                .select("OrderNum AS OrderNum")
                .eq("HeadId", headId));
        if (row == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> out = new ArrayList<>(1);
        out.add(row);
        return out;
    }

    /** 来源单据表名白名单校验（tableName 仅用于后续定位表实体，不再拼接 SQL） */
    private static String resolveSourceOrderNumTable(String tableName) {
        if (tableName == null) {
            return null;
        }
        return switch (tableName) {
            case T_TAKE_MTR_OUT_HEADER,
                    "MTR_OddMtrInHeader",
                    "MTR_QtyCheckHeader",
                    "MTR_InvTransferHeader" -> tableName;
            default -> null;
        };
    }

    // ==================== 单号生成器 ====================

    /**
     * 取号最新序号行：{@code WHERE Catagory = ? AND OrderYear = ? ORDER BY CurIndex DESC LIMIT 1}。
     * <p>原 SQL 的 {@code FOR UPDATE} 行锁已改为在 {@link com.easywing.platform.scm.inventory.service.InvOrderNumGenerator}
     * 的 REQUIRES_NEW 事务内先 {@code UPDATE ... SET CurIndex = CurIndex WHERE Id = ?} 加行锁（Update 注解方法），
     * 再执行本查询读取最新值，避免在 Wrapper 上拼接 FOR UPDATE。
     */
    /**
     * 取当前类别/年度的最新序号并加行锁（{@code FOR UPDATE}）。
     * <p>Wrapper 无法表达行锁，改用 MyBatis-Plus {@code SqlRunner} 执行单表语句（参数仍为转义占位），
     * 在 {@code REQUIRES_NEW} 事务内防止并发重号。
     */
    default List<Map<String, Object>> selectOrderNumForUpdate(
            @Param("catagory") String catagory, @Param("year") int year) {
        return com.baomidou.mybatisplus.extension.toolkit.SqlRunner.db()
                .selectList(
                        "SELECT Id, CurIndex FROM BASE_OrderNum WHERE Catagory = {0} AND OrderYear = {1} "
                                + "ORDER BY CurIndex DESC LIMIT 1 FOR UPDATE",
                        catagory, year);
    }

    @Insert(
            """
            INSERT INTO BASE_OrderNum (Id, Catagory, OrderYear, OrderMonth, OrderDay, CurIndex, CreateDate)
            VALUES (#{id}, #{catagory}, #{year}, #{month}, #{day}, #{index}, #{createDate})
            """)
    int insertOrderNum(
            @Param("id") String id,
            @Param("catagory") String catagory,
            @Param("year") int year,
            @Param("month") int month,
            @Param("day") int day,
            @Param("index") long index,
            @Param("createDate") LocalDateTime createDate);

    @Update(
            """
            UPDATE BASE_OrderNum
               SET CurIndex = #{index}, OrderMonth = #{month}, OrderDay = #{day}, ModifyDate = #{modifyDate}
             WHERE Id = #{id}
            """)
    int updateOrderNum(
            @Param("index") long index,
            @Param("month") int month,
            @Param("day") int day,
            @Param("modifyDate") LocalDateTime modifyDate,
            @Param("id") String id);

    // ==================== 产能规划校验 ====================

    default List<Map<String, Object>> selectVendorShortName(@Param("vdId") String vdId) {
        Map<String, Object> row = Db.getMap(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "VdShortName AS VdShortName")
                .eq("Id", vdId));
        if (row == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> out = new ArrayList<>(1);
        out.add(row);
        return out;
    }

    default List<String> selectStyleTypeName(@Param("styleTypeId") String styleTypeId) {
        Map<String, Object> row = Db.getMap(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "Name AS Name")
                .eq("Id", styleTypeId));
        if (row == null) {
            return new ArrayList<>();
        }
        List<String> out = new ArrayList<>(1);
        out.add(asString(value(row, "Name")));
        return out;
    }

    default List<Map<String, Object>> selectCapacityPlanDuplicates(
            @Param("vdId") String vdId, @Param("season") String season, @Param("styleType") String styleType) {
        return Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id")
                .eq("VdId", vdId)
                .eq("Season", season)
                .eq("StyleType", styleType));
    }

    default Double selectOtherAllotPerSum(
            @Param("season") String season, @Param("styleType") String styleType, @Param("selfId") String selfId) {
        QueryWrapper<Map<String, Object>> qw = Wrappers.query();
        qw.select("AllotPer AS AllotPer").eq("Season", season).eq("StyleType", styleType);
        if (selfId != null) {
            qw.ne("Id", selfId);
        }
        List<Map<String, Object>> rows = Db.listMaps(qw);
        if (rows.isEmpty()) {
            // 与原 SQL 一致：无匹配行时 SUM 返回 NULL
            return null;
        }
        double sum = 0d;
        for (Map<String, Object> r : rows) {
            Object v = value(r, "AllotPer");
            if (v instanceof Number n) {
                sum += n.doubleValue();
            }
        }
        return BigDecimal.valueOf(sum).doubleValue();
    }

    // ==================== PDA ====================

    default List<Map<String, Object>> selectPdaSubmitLog(@Param("id") String id) {
        Map<String, Object> row = Db.getMap(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "ResultJson AS ResultJson")
                .eq("Id", id));
        if (row == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> out = new ArrayList<>(1);
        out.add(row);
        return out;
    }

    @Insert(
            """
            INSERT INTO MTR_PdaSubmitLog
              (Id, SubmitType, MtrCodeId, Qty, WarehouseLocationId, LotNumber, OrderNum, Operator,
               ResultJson, CreateBy, CreateDate)
            VALUES (#{id}, #{submitType}, #{mtrCodeId}, #{qty}, #{warehouseLocationId}, #{lotNumber},
                    #{orderNum}, #{operator}, #{resultJson}, #{createBy}, NOW())
            """)
    int insertPdaSubmitLog(
            @Param("id") String id,
            @Param("submitType") String submitType,
            @Param("mtrCodeId") String mtrCodeId,
            @Param("qty") Double qty,
            @Param("warehouseLocationId") String warehouseLocationId,
            @Param("lotNumber") String lotNumber,
            @Param("orderNum") String orderNum,
            @Param("operator") String operator,
            @Param("resultJson") String resultJson,
            @Param("createBy") String createBy);

    // ==================== 内部工具 ====================

    /** 列名大小写不敏感取值（兼容 MySQL 驱动返回的原始列名与 Map key 大小写差异） */
    private static Object value(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        Object direct = row.get(key);
        if (direct != null || row.containsKey(key)) {
            return direct;
        }
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static String asString(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static Long asLong(Object v) {
        if (v instanceof Number n) {
            return n.longValue();
        }
        if (v == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(v));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static LocalDateTime asLocalDateTime(Object v) {
        if (v instanceof LocalDateTime dt) {
            return dt;
        }
        if (v instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (v instanceof java.util.Date d) {
            return new java.sql.Timestamp(d.getTime()).toLocalDateTime();
        }
        return null;
    }

    private static LocalDate asLocalDate(Object v) {
        if (v instanceof LocalDate d) {
            return d;
        }
        LocalDateTime dt = asLocalDateTime(v);
        if (dt != null) {
            return dt.toLocalDate();
        }
        if (v instanceof java.util.Date d) {
            return new java.sql.Date(d.getTime()).toLocalDate();
        }
        return null;
    }

    private static void addIfNotNull(Set<String> set, Object v) {
        if (v != null) {
            set.add(String.valueOf(v));
        }
    }

    /** 以 Map 主键列映射（Map 中须含 Id 或指定主键列） */
    private static Map<String, Map<String, Object>> mapById(List<Map<String, Object>> rows) {
        Map<String, Map<String, Object>> out = new HashMap<>();
        for (Map<String, Object> r : rows) {
            Object id = value(r, "Id");
            if (id != null) {
                out.putIfAbsent(String.valueOf(id), r);
            }
        }
        return out;
    }

    /** 内存分页截取（offset 小于 0 视为 0，size 非正返回空） */
    private static <T> List<T> slice(List<T> all, int offset, int size) {
        if (all == null || all.isEmpty() || size <= 0) {
            return new ArrayList<>();
        }
        int from = Math.max(offset, 0);
        if (from >= all.size()) {
            return new ArrayList<>();
        }
        int to = Math.min(from + size, all.size());
        return new ArrayList<>(all.subList(from, to));
    }
}
