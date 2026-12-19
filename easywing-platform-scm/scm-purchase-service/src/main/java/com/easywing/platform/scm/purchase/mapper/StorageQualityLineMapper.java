package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.StorageQualityLine;
import java.util.ArrayList;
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
 * StorageQualityLine Mapper
 * <p>
 * 原注解式 SQL 已改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * 主表走 {@code LambdaQueryWrapper<StorageQualityLine>}，
 * 跨服务表（MTR_MaterielCode / MTR_Materiel / MTR_Warehouse）通过 {@link PurchaseLookupExt} 轻量实体查询。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface StorageQualityLineMapper extends BaseMapper<StorageQualityLine> {

    /**
     * 入库质检单打印明细（原 {@code MtrIn_Print}）：物料/规格/颜色/门幅/单位/数量/单价/仓库。
     */
    default List<Map<String, Object>> selectPrintLines(@Param("headId") String headId) {
        List<StorageQualityLine> lines = this.selectList(new LambdaQueryWrapper<StorageQualityLine>()
                .select(
                        StorageQualityLine::getLineId,
                        StorageQualityLine::getHeadId,
                        StorageQualityLine::getMtrCodeId,
                        StorageQualityLine::getStorageQty,
                        StorageQualityLine::getUnitPrice,
                        StorageQualityLine::getWarehouseId)
                .eq(StorageQualityLine::getHeadId, headId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> mtrCodeIds = new LinkedHashSet<>();
        Set<String> warehouseIds = new LinkedHashSet<>();
        for (StorageQualityLine ql : lines) {
            if (ql.getMtrCodeId() != null) {
                mtrCodeIds.add(ql.getMtrCodeId());
            }
            if (ql.getWarehouseId() != null) {
                warehouseIds.add(ql.getWarehouseId());
            }
        }
        // MTR_MaterielCode：Id -> MtrId / ItemName
        Map<String, Map<String, Object>> mcById = new HashMap<>();
        Set<String> mtrIds = new LinkedHashSet<>();
        if (!mtrCodeIds.isEmpty()) {
            List<Map<String, Object>> mcs = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                    new QueryWrapper<Map<String, Object>>()
                            .select("Id AS Id", "MtrId AS MtrId", "ItemName AS ItemName")
                            .in("Id", mtrCodeIds));
            for (Map<String, Object> mc : mcs) {
                Object id = ciGet(mc, "Id");
                if (id != null) {
                    mcById.put(String.valueOf(id), mc);
                    Object mtrId = ciGet(mc, "MtrId");
                    if (mtrId != null) {
                        mtrIds.add(String.valueOf(mtrId));
                    }
                }
            }
        }
        // MTR_Materiel：Id -> MtrCode / MtrName / MtrStandard / MtrWidth / MtrUnit
        Map<String, Map<String, Object>> mtrById = new HashMap<>();
        if (!mtrIds.isEmpty()) {
            List<Map<String, Object>> mtrs =
                    com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                            new QueryWrapper<Map<String, Object>>()
                                    .select(
                                            "Id AS Id",
                                            "MtrCode AS MtrCode",
                                            "MtrName AS MtrName",
                                            "MtrStandard AS MtrStandard",
                                            "MtrWidth AS MtrWidth",
                                            "MtrUnit AS MtrUnit")
                                    .in("Id", mtrIds));
            for (Map<String, Object> mtr : mtrs) {
                Object id = ciGet(mtr, "Id");
                if (id != null) {
                    mtrById.put(String.valueOf(id), mtr);
                }
            }
        }
        // MTR_Warehouse：Id -> WarehouseName
        Map<String, Object> warehouseNameById = new HashMap<>();
        if (!warehouseIds.isEmpty()) {
            List<Map<String, Object>> ws = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                    new QueryWrapper<Map<String, Object>>()
                            .select("Id AS Id", "WarehouseName AS WarehouseName")
                            .in("Id", warehouseIds));
            for (Map<String, Object> w : ws) {
                Object id = ciGet(w, "Id");
                if (id != null) {
                    warehouseNameById.put(String.valueOf(id), ciGet(w, "WarehouseName"));
                }
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>(lines.size());
        for (StorageQualityLine ql : lines) {
            Map<String, Object> mc = ql.getMtrCodeId() == null ? null : mcById.get(ql.getMtrCodeId());
            Object mtrId = mc == null ? null : ciGet(mc, "MtrId");
            Map<String, Object> mtr = mtrId == null ? null : mtrById.get(String.valueOf(mtrId));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", ql.getLineId());
            row.put("itemCode", mtr == null ? null : ciGet(mtr, "MtrCode"));
            row.put("itemName", mtr == null ? null : ciGet(mtr, "MtrName"));
            row.put("mtrStandard", mtr == null ? null : ciGet(mtr, "MtrStandard"));
            row.put("mtrWidth", mtr == null ? null : ciGet(mtr, "MtrWidth"));
            row.put("mtrUnit", mtr == null ? null : ciGet(mtr, "MtrUnit"));
            row.put("colorName", mc == null ? null : ciGet(mc, "ItemName"));
            row.put("storageQty", ql.getStorageQty());
            row.put("unitPrice", ql.getUnitPrice());
            row.put("warehouseName", ql.getWarehouseId() == null ? null : warehouseNameById.get(ql.getWarehouseId()));
            rows.add(row);
        }
        // ORDER BY mtr.MtrCode（NULL 最小，保持稳定）
        rows.sort(Comparator.comparing(
                r -> r.get("itemCode") == null ? null : String.valueOf(r.get("itemCode")),
                Comparator.nullsFirst(Comparator.naturalOrder())));
        return rows;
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
}
