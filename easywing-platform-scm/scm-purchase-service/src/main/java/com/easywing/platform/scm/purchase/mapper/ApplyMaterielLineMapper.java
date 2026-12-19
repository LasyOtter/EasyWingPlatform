package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielLine;
import com.easywing.platform.scm.purchase.entity.MaterielHeader;
import com.easywing.platform.scm.purchase.entity.Vendor;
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
 * ApplyMaterielLine Mapper
 * <p>
 * 原注解式关联 SQL 已改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * 主表走 {@code LambdaQueryWrapper<ApplyMaterielLine>}；
 * 跨服务表（MTR_MaterielCode / MTR_Materiel / MTR_VdMateriel / MTR_Warehouse / MTR_Inventory）
 * 通过 {@link PurchaseLookupExt} 轻量实体查询，列别名（前端依赖）保持不变。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ApplyMaterielLineMapper extends BaseMapper<ApplyMaterielLine> {

    /**
     * 物料申购单打印明细（原 {@code Print_ApplyMateriel}）。
     * <p>保留原列别名（前端依赖）、可售库存口径（排除名称含「跨速」的仓库）与排序。
     *
     * @param headId 申购单 HeadId
     */
    default List<Map<String, Object>> selectPrintData(@Param("headId") String headId) {
        List<ApplyMaterielLine> lines =
                this.selectList(new LambdaQueryWrapper<ApplyMaterielLine>().eq(ApplyMaterielLine::getHeadId, headId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> mtrCodeIds = new LinkedHashSet<>();
        Set<String> poMaterielIds = new LinkedHashSet<>();
        for (ApplyMaterielLine l : lines) {
            if (l.getMtrCodeId() != null) {
                mtrCodeIds.add(l.getMtrCodeId());
            }
            if (l.getPoMaterielId() != null) {
                poMaterielIds.add(l.getPoMaterielId());
            }
        }

        // MTR_MaterielCode：Id -> MtrId / ItemName / DefaultVdMtrId
        Map<String, Map<String, Object>> mcById = new HashMap<>();
        Set<String> mtrIds = new LinkedHashSet<>();
        Set<String> vdMtrIds = new LinkedHashSet<>();
        if (!mtrCodeIds.isEmpty()) {
            for (Map<String, Object> mc : com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                    new QueryWrapper<Map<String, Object>>()
                            .select(
                                    "Id AS Id",
                                    "MtrId AS MtrId",
                                    "ItemName AS ItemName",
                                    "DefaultVdMtrId AS DefaultVdMtrId")
                            .in("Id", mtrCodeIds))) {
                Object id = ciGet(mc, "Id");
                if (id != null) {
                    mcById.put(String.valueOf(id), mc);
                    Object mtrId = ciGet(mc, "MtrId");
                    if (mtrId != null) {
                        mtrIds.add(String.valueOf(mtrId));
                    }
                    Object vdMtrId = ciGet(mc, "DefaultVdMtrId");
                    if (vdMtrId != null) {
                        vdMtrIds.add(String.valueOf(vdMtrId));
                    }
                }
            }
        }
        // MTR_Materiel：Id -> MtrCode / MtrName / MtrStandard / MtrUnit / MtrWidth / CheckStatus
        Map<String, Map<String, Object>> mtrById = new HashMap<>();
        if (!mtrIds.isEmpty()) {
            for (Map<String, Object> mtr : com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                    new QueryWrapper<Map<String, Object>>()
                            .select(
                                    "Id AS Id",
                                    "MtrCode AS MtrCode",
                                    "MtrName AS MtrName",
                                    "MtrStandard AS MtrStandard",
                                    "MtrUnit AS MtrUnit",
                                    "MtrWidth AS MtrWidth",
                                    "CheckStatus AS CheckStatus")
                            .in("Id", mtrIds))) {
                Object id = ciGet(mtr, "Id");
                if (id != null) {
                    mtrById.put(String.valueOf(id), mtr);
                }
            }
        }
        // MTR_VdMateriel：Id -> VdId / VdColorCode
        Map<String, Map<String, Object>> mvById = new HashMap<>();
        Set<String> vdIds = new LinkedHashSet<>();
        if (!vdMtrIds.isEmpty()) {
            for (Map<String, Object> mv : com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                    new QueryWrapper<Map<String, Object>>()
                            .select("Id AS Id", "VdId AS VdId", "VdColorCode AS VdColorCode")
                            .in("Id", vdMtrIds))) {
                Object id = ciGet(mv, "Id");
                if (id != null) {
                    mvById.put(String.valueOf(id), mv);
                    Object vdId = ciGet(mv, "VdId");
                    if (vdId != null) {
                        vdIds.add(String.valueOf(vdId));
                    }
                }
            }
        }
        // VD_Vendor：Id -> VdShortName
        Map<String, Object> vdShortNameById = new HashMap<>();
        if (!vdIds.isEmpty()) {
            List<String> idList = new ArrayList<>(vdIds);
            for (Vendor v : com.baomidou.mybatisplus.extension.toolkit.Db.list(new LambdaQueryWrapper<Vendor>()
                    .select(Vendor::getId, Vendor::getVdShortName)
                    .in(Vendor::getId, idList))) {
                vdShortNameById.put(v.getId(), v.getVdShortName());
            }
        }
        // PO_MaterielHeader：HeadId -> OrderNum
        Map<String, String> poOrderNumByHeadId = new HashMap<>();
        if (!poMaterielIds.isEmpty()) {
            for (MaterielHeader po :
                    com.baomidou.mybatisplus.extension.toolkit.Db.list(new LambdaQueryWrapper<MaterielHeader>()
                            .select(MaterielHeader::getHeadId, MaterielHeader::getOrderNum)
                            .in(MaterielHeader::getHeadId, poMaterielIds))) {
                poOrderNumByHeadId.put(po.getHeadId(), po.getOrderNum());
            }
        }
        // 可售库存口径：排除 WarehouseName LIKE '%跨速%' 的仓库后，按 MtrCodeId 汇总 Quantity
        Map<String, Double> invQtyByMtrCodeId = queryAvailableInventoryQty(mtrCodeIds);

        List<Map<String, Object>> rows = new ArrayList<>(lines.size());
        for (ApplyMaterielLine l : lines) {
            Map<String, Object> mc = l.getMtrCodeId() == null ? null : mcById.get(l.getMtrCodeId());
            Object mtrId = mc == null ? null : ciGet(mc, "MtrId");
            Map<String, Object> mtr = mtrId == null ? null : mtrById.get(String.valueOf(mtrId));
            Object vdMtrId = mc == null ? null : ciGet(mc, "DefaultVdMtrId");
            Map<String, Object> mv = vdMtrId == null ? null : mvById.get(String.valueOf(vdMtrId));
            Object vdId = mv == null ? null : ciGet(mv, "VdId");
            double purchaseQty = l.getPurchaseQty() == null ? 0d : l.getPurchaseQty();
            double unitPrice = l.getUnitPrice() == null ? 0d : l.getUnitPrice();
            double invQty = l.getMtrCodeId() == null ? 0d : invQtyByMtrCodeId.getOrDefault(l.getMtrCodeId(), 0d);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("reqQty", l.getReqQty());
            row.put("isUrgent", l.getIsUrgent());
            row.put("unitPrice", l.getUnitPrice());
            row.put("purchaseQty", l.getPurchaseQty());
            row.put("reqStorageDate", l.getReqStorageDate());
            row.put("status", l.getStatus());
            row.put("orderNum", l.getOrderNum());
            row.put("designCode", l.getDesignCode());
            row.put("itemCode", mtr == null ? null : ciGet(mtr, "MtrCode"));
            row.put("itemName", mtr == null ? null : ciGet(mtr, "MtrName"));
            row.put("mtrStandard", mtr == null ? null : ciGet(mtr, "MtrStandard"));
            row.put("mtrUnit", mtr == null ? null : ciGet(mtr, "MtrUnit"));
            row.put("mtrWidth", mtr == null ? null : ciGet(mtr, "MtrWidth"));
            row.put("checkStatus", mtr == null ? null : ciGet(mtr, "CheckStatus"));
            row.put("colorName", mc == null ? null : ciGet(mc, "ItemName"));
            row.put("vdShortName", vdId == null ? null : vdShortNameById.get(String.valueOf(vdId)));
            row.put("vdColorCode", mv == null ? null : ciGet(mv, "VdColorCode"));
            row.put("purchaseAmt", purchaseQty * unitPrice);
            row.put("poOrderNum", l.getPoMaterielId() == null ? null : poOrderNumByHeadId.get(l.getPoMaterielId()));
            row.put("invQty", invQty);
            rows.add(row);
        }
        // ORDER BY l.OrderNum, mtr.MtrCode（NULL 最小，稳定排序）
        rows.sort(Comparator.comparing(
                        (Map<String, Object> r) -> r.get("orderNum") == null ? null : String.valueOf(r.get("orderNum")),
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(
                        r -> r.get("itemCode") == null ? null : String.valueOf(r.get("itemCode")),
                        Comparator.nullsFirst(Comparator.naturalOrder())));
        return rows;
    }

    /** 可售库存：MTR_Inventory 按 MtrCodeId 汇总 Quantity，仅统计仓库名不含「跨速」的仓库 */
    private static Map<String, Double> queryAvailableInventoryQty(Set<String> mtrCodeIds) {
        Map<String, Double> out = new HashMap<>();
        if (mtrCodeIds.isEmpty()) {
            return out;
        }
        // 排除仓库：WarehouseName LIKE '%跨速%'
        List<Map<String, Object>> excluded =
                com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                        new QueryWrapper<Map<String, Object>>()
                                .select("Id AS Id")
                                .like("WarehouseName", "跨速"));
        Set<String> excludedIds = new LinkedHashSet<>();
        for (Map<String, Object> w : excluded) {
            Object id = ciGet(w, "Id");
            if (id != null) {
                excludedIds.add(String.valueOf(id));
            }
        }
        QueryWrapper<Map<String, Object>> qw = new QueryWrapper<>();
        qw.select("MtrCodeId AS MtrCodeId", "SUM(Quantity) AS invQty");
        qw.in("MtrCodeId", mtrCodeIds);
        if (!excludedIds.isEmpty()) {
            qw.notIn("WarehouseLocationId", excludedIds);
        } else {
            qw.isNotNull("WarehouseLocationId");
        }
        qw.groupBy("MtrCodeId");
        for (Map<String, Object> r : com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(qw)) {
            Object codeId = ciGet(r, "MtrCodeId");
            Object qty = ciGet(r, "invQty");
            if (codeId != null) {
                out.put(String.valueOf(codeId), qty instanceof Number n ? n.doubleValue() : 0d);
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
}
