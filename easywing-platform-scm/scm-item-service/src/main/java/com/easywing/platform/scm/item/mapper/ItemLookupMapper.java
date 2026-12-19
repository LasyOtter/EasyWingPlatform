package com.easywing.platform.scm.item.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.easywing.platform.scm.item.entity.ItemCertificate;
import com.easywing.platform.scm.item.entity.ItemPaper;
import com.easywing.platform.scm.item.entity.ItemSkc;
import com.easywing.platform.scm.item.entity.OutsideItem;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品域跨表查询 Mapper（打印数据 / 名称回填 / 颜色候选）。
 * <p>
 * 原注解式关联查询已全部改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * 本服务实体（DS_ItemSkc / DS_ItemBarCode / DS_ItemBomLine / DS_ItemCertificate / DS_ItemPaper / DS_OutsideItem）
 * 走 {@code Db.lambdaQuery}；跨服务表（BASE_Color / BASE_Size / DS_Design / DS_DevBomHeader / MTR_* / CST_* /
 * VD_Vendor）走 {@code QueryWrapper} + {@code selectMaps}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ItemLookupMapper {

    String T_SKC = "DS_ItemSkc";
    String T_COLOR = "BASE_Color";
    String T_SIZE = "BASE_Size";
    String T_DESIGN = "DS_Design";
    String T_DEV_BOM = "DS_DevBomHeader";
    String T_CERTIFICATE = "DS_ItemCertificate";
    String T_BAR_CODE = "DS_ItemBarCode";
    String T_PAPER = "DS_ItemPaper";
    String T_OUTSIDE = "DS_OutsideItem";
    String T_BOM_LINE = "DS_ItemBomLine";
    String T_MTR_CODE = "MTR_MaterielCode";
    String T_MTR = "MTR_Materiel";
    String T_VD_MTR = "MTR_VdMateriel";
    String T_VENDOR = "VD_Vendor";
    String T_VD_MTR_PRICE = "CST_VdMtrPrice";

    /** SKC 大货款号存在性（按 ItemSkc / ItemSpu） */
    default long countSkcByItemSkc(@Param("value") String value) {
        return Db.lambdaQuery(ItemSkc.class).eq(ItemSkc::getItemSkc, value).count();
    }

    default long countSkcByItemSpu(@Param("value") String value) {
        return Db.lambdaQuery(ItemSkc.class).eq(ItemSkc::getItemSpu, value).count();
    }

    default long countSizeByCode(@Param("sizeCode") String sizeCode) {
        return Db.count(Wrappers.<Map<String, Object>>query().eq("SizeCode", sizeCode));
    }

    default long countDesignById(@Param("id") String id) {
        return Db.count(Wrappers.<Map<String, Object>>query().eq("Id", id));
    }

    default long countDevBomByDesignColor(@Param("dsId") String dsId, @Param("colorId") String colorId) {
        return Db.count(Wrappers.<Map<String, Object>>query().eq("DsId", dsId).eq("ColorId", colorId));
    }

    /** 条码/水洗唛打印数据（按款号或 SKU，两个条件可同时生效） */
    default List<Map<String, Object>> selectBarCodePrintData(
            @Param("itemSkc") String itemSkc, @Param("itemSku") String itemSku) {
        // 原 SQL：skc LEFT JOIN col / c / b，WHERE skc.ItemSkc=? AND skc.ItemSkc IN (SELECT s2.ItemSkc FROM DS_ItemSkc s2
        // WHERE s2.ItemSkc=sku)
        QueryWrapper<ItemSkc> q = Wrappers.query();
        if (itemSkc != null && !itemSkc.isEmpty()) {
            q.eq("ItemSkc", itemSkc);
        }
        if (itemSku != null && !itemSku.isEmpty()) {
            // 子查询原样：只保留存在于 DS_ItemSkc 且 ItemSkc = itemSku 的款号
            boolean skuExists = Db.count(Wrappers.query().eq("ItemSkc", itemSku)) > 0;
            if (!skuExists) {
                return new ArrayList<>();
            }
            q.in("ItemSkc", Collections.singletonList(itemSku));
        }
        q.orderByAsc("ItemSkc");
        List<ItemSkc> skcs = Db.list(q);
        if (skcs.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> skcCodes = new LinkedHashSet<>();
        Set<String> colorIds = new LinkedHashSet<>();
        for (ItemSkc s : skcs) {
            if (s.getItemSkc() != null) {
                skcCodes.add(s.getItemSkc());
            }
            if (s.getColorId() != null) {
                colorIds.add(s.getColorId());
            }
        }
        Map<String, List<Map<String, Object>>> certsBySkc = groupBy(
                Db.listMaps(Wrappers.<Map<String, Object>>query()
                        .select("ItemSkc AS ItemSkc", "SizeCode AS SizeCode", "SizeName AS SizeName")
                        .in("ItemSkc", skcCodes)
                        .orderByAsc("SizeCode")),
                "ItemSkc");
        Map<String, List<Map<String, Object>>> barsByKey = groupBy(
                Db.listMaps(Wrappers.<Map<String, Object>>query()
                        .select(
                                "ItemSkc AS ItemSkc",
                                "ItemSku AS ItemSku",
                                "ItemBarCode AS ItemBarCode",
                                "GuiGe AS GuiGe")
                        .in("ItemSkc", skcCodes)),
                "ItemSkc");
        Map<String, String> colorNames = colorNameMap(colorIds);

        List<Map<String, Object>> rows = new ArrayList<>();
        List<ItemSkc> ordered = new ArrayList<>(skcs);
        ordered.sort(Comparator.comparing(ItemSkc::getItemSkc, Comparator.nullsLast(Comparator.naturalOrder())));
        for (ItemSkc s : ordered) {
            List<Map<String, Object>> certs = certsBySkc.getOrDefault(s.getItemSkc(), new ArrayList<>());
            if (certs.isEmpty()) {
                certs = Collections.singletonList(Collections.emptyMap());
            }
            for (Map<String, Object> c : certs) {
                // 条码按 b.ItemSku = skc.ItemSkc 过滤
                String barCode = null;
                String guiGe = null;
                for (Map<String, Object> b : barsByKey.getOrDefault(s.getItemSkc(), Collections.emptyList())) {
                    if (Objects.equals(value(b, "ItemSku"), s.getItemSkc())) {
                        barCode = asString(value(b, "ItemBarCode"));
                        guiGe = asString(value(b, "GuiGe"));
                        break;
                    }
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("itemSkc", s.getItemSkc());
                row.put("itemName", s.getItemName());
                row.put("itemSpu", s.getItemSpu());
                row.put("colorNames", s.getColorId() == null ? null : colorNames.get(s.getColorId()));
                row.put("sizeGroup", s.getSizeGroup());
                row.put("tagPrice", s.getTagPrice());
                row.put("standardPrice", s.getStandardPrice());
                row.put("onePrice", s.getOnePrice());
                row.put("sizeCode", asString(value(c, "SizeCode")));
                row.put("sizeName", asString(value(c, "SizeName")));
                row.put("barCode", barCode);
                row.put("guiGe", guiGe);
                rows.add(row);
            }
        }
        return rows;
    }

    /** 大货 BOM 打印明细 */
    default List<Map<String, Object>> selectBomPrintLines(@Param("headId") String headId) {
        List<Map<String, Object>> lines = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select(
                        "LineId AS lineId",
                        "MtrCatagory AS mtrCatagory",
                        "UsePart AS usePart",
                        "BevUseNum AS bevUseNum",
                        "ItemUseNum AS itemUseNum",
                        "NewUseNum AS newUseNum",
                        "Wastage AS wastage",
                        "MtrCodeId AS MtrCodeId",
                        "VdMtrId AS VdMtrId")
                .eq("HeadId", headId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        // 主材质：il.MtrCodeId → mc.Id → mc.MtrId → mtr.Id
        Set<String> mtrCodeIds = collect(lines, "MtrCodeId");
        Set<String> vdMtrIds = collect(lines, "VdMtrId");
        Map<String, Map<String, Object>> mtrCodeById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "MtrId AS MtrId", "ItemName AS ItemName")
                .in("Id", mtrCodeIds)));
        Set<String> mtrIds = new LinkedHashSet<>();
        for (Map<String, Object> mc : mtrCodeById.values()) {
            Object id = value(mc, "MtrId");
            if (id != null) {
                mtrIds.add(String.valueOf(id));
            }
        }
        Map<String, Map<String, Object>> mtrById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "MtrCode AS MtrCode", "MtrName AS MtrName", "MtrUnit AS MtrUnit")
                .in("Id", mtrIds)));
        // 供应商物料：mv.Id → mv.VdId → v.Id
        Map<String, Map<String, Object>> vdMtrById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "VdId AS VdId", "VdColorCode AS VdColorCode")
                .in("Id", vdMtrIds)));
        Set<String> vdIds = new LinkedHashSet<>();
        for (Map<String, Object> mv : vdMtrById.values()) {
            Object id = value(mv, "VdId");
            if (id != null) {
                vdIds.add(String.valueOf(id));
            }
        }
        Map<String, String> vendorNames = new HashMap<>();
        for (Map<String, Object> v : Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "VdShortName AS VdShortName")
                .in("Id", vdIds))) {
            vendorNames.put(String.valueOf(value(v, "Id")), asString(value(v, "VdShortName")));
        }
        // 价格：p.VdMtrId = il.VdMtrId，PriceStatus=1 且生效日期包含今天
        LocalDateTime today = LocalDateTime.now();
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
                    .eq("PriceStatus", 1)
                    // 原条件 DATE(NOW()) BETWEEN DATE(p.StartDate) AND DATE(p.EndDate)
                    .apply("DATE(NOW()) BETWEEN DATE(StartDate) AND DATE(EndDate)"))) {
                priceByVdMtr.putIfAbsent(String.valueOf(value(p, "VdMtrId")), p);
            }
        }

        List<Map<String, Object>> out = new ArrayList<>(lines.size());
        for (Map<String, Object> il : lines) {
            Object mtrCodeId = value(il, "MtrCodeId");
            Object vdMtrId = value(il, "VdMtrId");
            Map<String, Object> mc = mtrCodeId == null ? null : mtrCodeById.get(String.valueOf(mtrCodeId));
            Map<String, Object> mv = vdMtrId == null ? null : vdMtrById.get(String.valueOf(vdMtrId));
            Map<String, Object> mtr = null;
            if (mc != null && value(mc, "MtrId") != null) {
                mtr = mtrById.get(String.valueOf(value(mc, "MtrId")));
            }
            Map<String, Object> p = vdMtrId == null ? null : priceByVdMtr.get(String.valueOf(vdMtrId));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", value(il, "lineId"));
            row.put("mtrCatagory", value(il, "mtrCatagory"));
            row.put("usePart", value(il, "usePart"));
            row.put("bevUseNum", value(il, "bevUseNum"));
            row.put("itemUseNum", value(il, "itemUseNum"));
            row.put("newUseNum", value(il, "newUseNum"));
            row.put("wastage", value(il, "wastage"));
            row.put("itemCode", mtr == null ? null : value(mtr, "MtrCode"));
            row.put("itemName", mtr == null ? null : value(mtr, "MtrName"));
            row.put("mtrUnit", mtr == null ? null : value(mtr, "MtrUnit"));
            row.put("colorName", mc == null ? null : value(mc, "ItemName"));
            row.put("vdColorCode", mv == null ? null : value(mv, "VdColorCode"));
            row.put("vdShortName", mv == null ? null : vendorNames.get(String.valueOf(value(mv, "VdId"))));
            row.put("itemPrice", p == null ? null : value(p, "ItemPrice"));
            row.put("taxPoint", p == null ? null : value(p, "TaxPoint"));
            out.add(row);
        }
        // ORDER BY il.MtrCatagory, il.UsePart（稳定排序）
        out.sort(Comparator.comparing(
                        (Map<String, Object> r) -> asString(r.get("mtrCatagory")),
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(r -> asString(r.get("usePart")), Comparator.nullsFirst(Comparator.naturalOrder())));
        return out;
    }

    /** 大货 BOM 打印抬头 SKC 信息 */
    default Map<String, Object> selectBomPrintSkc(@Param("skcId") String skcId) {
        ItemSkc skc = Db.getById(skcId, ItemSkc.class);
        if (skc == null) {
            return null;
        }
        String colorName = null;
        if (skc.getColorId() != null) {
            Map<String, Object> col =
                    Db.getMap(Wrappers.query().select("Name AS Name").eq("Id", skc.getColorId()));
            colorName = col == null ? null : asString(value(col, "Name"));
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("itemSkc", skc.getItemSkc());
        row.put("itemName", skc.getItemName());
        row.put("itemSpu", skc.getItemSpu());
        row.put("colorNames", colorName);
        row.put("sizeGroup", skc.getSizeGroup());
        return row;
    }

    /** 开发 BOM 颜色候选 */
    default List<Map<String, Object>> selectBomColors(@Param("dsId") String dsId) {
        // 原 SQL：DS_DevBomHeader h LEFT JOIN BASE_Color c，WHERE h.DsId=? AND h.ColorId IS NOT NULL，
        // SELECT DISTINCT colorId, CONCAT(c.Name,'(',c.Code,')')
        List<Map<String, Object>> headers = Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("DISTINCT ColorId AS ColorId")
                .eq("DsId", dsId)
                .isNotNull("ColorId"));
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> colorIds = new LinkedHashSet<>();
        for (Map<String, Object> h : headers) {
            colorIds.add(String.valueOf(value(h, "ColorId")));
        }
        Map<String, Map<String, Object>> colorById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "Name AS Name", "Code AS Code")
                .in("Id", colorIds)));
        List<Map<String, Object>> out = new ArrayList<>();
        for (String colorId : colorIds) {
            Map<String, Object> c = colorById.get(colorId);
            String fullName = concatColorName(
                    c == null ? null : asString(value(c, "Name")), c == null ? null : asString(value(c, "Code")));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("colorId", colorId);
            row.put("colorFullName", fullName);
            out.add(row);
        }
        return out;
    }

    /** 验款证列表回填款号/设计/尺码名称 */
    default List<Map<String, Object>> selectCertificateWithDetail() {
        List<ItemCertificate> certs = Db.lambdaQuery(ItemCertificate.class).list();
        if (certs.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> itemSkcs = new LinkedHashSet<>();
        Set<String> sizeCodes = new LinkedHashSet<>();
        for (ItemCertificate ic : certs) {
            if (ic.getItemSkc() != null) {
                itemSkcs.add(ic.getItemSkc());
            }
            if (ic.getSizeCode() != null) {
                sizeCodes.add(ic.getSizeCode());
            }
        }
        Map<String, ItemSkc> skcByCode = new HashMap<>();
        if (!itemSkcs.isEmpty()) {
            for (ItemSkc s : Db.lambdaQuery(ItemSkc.class)
                    .in(ItemSkc::getItemSkc, itemSkcs)
                    .list()) {
                skcByCode.putIfAbsent(s.getItemSkc(), s);
            }
        }
        Set<String> dsIds = new LinkedHashSet<>();
        for (ItemSkc s : skcByCode.values()) {
            if (s.getDsId() != null) {
                dsIds.add(s.getDsId());
            }
        }
        Map<String, String> designCodes = new HashMap<>();
        for (Map<String, Object> d : Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "DesignCode AS DesignCode")
                .in("Id", dsIds))) {
            designCodes.put(String.valueOf(value(d, "Id")), asString(value(d, "DesignCode")));
        }
        Map<String, String> sizeNames = new HashMap<>();
        for (Map<String, Object> s : Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("SizeCode AS SizeCode", "SizeName AS SizeName")
                .in("SizeCode", sizeCodes))) {
            sizeNames.putIfAbsent(String.valueOf(value(s, "SizeCode")), asString(value(s, "SizeName")));
        }

        List<ItemCertificate> ordered = new ArrayList<>(certs);
        ordered.sort(
                Comparator.comparing(ItemCertificate::getCreateDate, Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>(ordered.size());
        for (ItemCertificate ic : ordered) {
            ItemSkc skc = ic.getItemSkc() == null ? null : skcByCode.get(ic.getItemSkc());
            String sizeName = ic.getSizeCode() == null ? null : sizeNames.get(ic.getSizeCode());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", ic.getId());
            row.put("itemSkc", ic.getItemSkc());
            row.put("itemSku", ic.getItemSku());
            row.put("sizeCode", ic.getSizeCode());
            row.put("sizeName", sizeName != null ? sizeName : ic.getSizeName());
            row.put("itemName", skc == null ? null : skc.getItemName());
            row.put("itemSpu", skc == null ? null : skc.getItemSpu());
            row.put("designCode", skc == null || skc.getDsId() == null ? null : designCodes.get(skc.getDsId()));
            row.put("remark", ic.getRemark());
            row.put("createBy", ic.getCreateBy());
            row.put("createDate", ic.getCreateDate());
            out.add(row);
        }
        return out;
    }

    /** 大货款号列表回填颜色与款号名称 */
    default List<Map<String, Object>> selectPaperWithDetail() {
        List<ItemPaper> papers = Db.lambdaQuery(ItemPaper.class).list();
        if (papers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> colorIds = new LinkedHashSet<>();
        Set<String> spus = new LinkedHashSet<>();
        for (ItemPaper p : papers) {
            if (p.getColorId() != null) {
                colorIds.add(p.getColorId());
            }
            if (p.getItemSpu() != null) {
                spus.add(p.getItemSpu());
            }
        }
        Map<String, Map<String, Object>> colorById = mapById(Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "Name AS Name", "Code AS Code")
                .in("Id", colorIds)));
        // 每个 ItemSpu 取一条 DS_ItemSkc 的 ItemName（原 SQL 为 LIMIT 1）
        Map<String, String> itemNameBySpu = new HashMap<>();
        if (!spus.isEmpty()) {
            for (Map<String, Object> s : Db.listMaps(Wrappers.<Map<String, Object>>query()
                    .select("ItemSpu AS ItemSpu", "ItemName AS ItemName")
                    .in("ItemSpu", spus))) {
                String spu = asString(value(s, "ItemSpu"));
                if (spu != null) {
                    itemNameBySpu.putIfAbsent(spu, asString(value(s, "ItemName")));
                }
            }
        }

        List<ItemPaper> ordered = new ArrayList<>(papers);
        ordered.sort(Comparator.comparing(ItemPaper::getCreateDate, Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>(ordered.size());
        for (ItemPaper p : ordered) {
            Map<String, Object> c = p.getColorId() == null ? null : colorById.get(p.getColorId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", p.getId());
            row.put("itemSpu", p.getItemSpu());
            row.put("colorId", p.getColorId());
            row.put("colorName", c == null ? null : value(c, "Name"));
            row.put("colorCode", c == null ? null : value(c, "Code"));
            row.put("itemPaperFilePath", p.getItemPaperFilePath());
            row.put("itemPaperFileName", p.getItemPaperFileName());
            row.put("itemName", p.getItemSpu() == null ? null : itemNameBySpu.get(p.getItemSpu()));
            row.put("remark", p.getRemark());
            row.put("createBy", p.getCreateBy());
            row.put("createDate", p.getCreateDate());
            out.add(row);
        }
        return out;
    }

    /** 外协商品列表回填设计/颜色名称 */
    default List<Map<String, Object>> selectOutsideItemWithDetail() {
        List<OutsideItem> items = Db.lambdaQuery(OutsideItem.class).list();
        if (items.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> colorIds = new LinkedHashSet<>();
        for (OutsideItem o : items) {
            if (o.getColorId() != null) {
                colorIds.add(o.getColorId());
            }
        }
        Map<String, String> colorNames = colorNameMap(colorIds);

        List<OutsideItem> ordered = new ArrayList<>(items);
        ordered.sort(Comparator.comparing(OutsideItem::getCreateDate, Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>(ordered.size());
        for (OutsideItem o : ordered) {
            String colorName = o.getColorId() == null ? null : colorNames.get(o.getColorId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", o.getId());
            row.put("designCode", o.getDesignCode());
            row.put("dsId", o.getDsId());
            row.put("brandName", o.getBrandName());
            row.put("colorId", o.getColorId());
            row.put("colorName", colorName != null ? colorName : o.getColorName());
            row.put("itemSkc", o.getItemSkc());
            row.put("designYear", o.getDesignYear());
            row.put("designSeason", o.getDesignSeason());
            row.put("styleType1", o.getStyleType1());
            row.put("styleType2", o.getStyleType2());
            row.put("styleType3", o.getStyleType3());
            row.put("styleType1Name", o.getStyleType1Name());
            row.put("styleType2Name", o.getStyleType2Name());
            row.put("styleType3Name", o.getStyleType3Name());
            row.put("processCategory", o.getProcessCategory());
            row.put("devCategory", o.getDevCategory());
            row.put("vdId", o.getVdId());
            row.put("vdShortName", o.getVdShortName());
            row.put("standardPrice", o.getStandardPrice());
            row.put("tagPrice", o.getTagPrice());
            row.put("platform", o.getPlatform());
            row.put("dsRemark", o.getDsRemark());
            row.put("remark", o.getRemark());
            row.put("createBy", o.getCreateBy());
            row.put("createDate", o.getCreateDate());
            out.add(row);
        }
        return out;
    }

    // ===== 内存合并辅助 =====

    default Map<String, String> colorNameMap(Set<String> colorIds) {
        Map<String, String> names = new HashMap<>();
        if (colorIds.isEmpty()) {
            return names;
        }
        for (Map<String, Object> c : Db.listMaps(Wrappers.<Map<String, Object>>query()
                .select("Id AS Id", "Name AS Name")
                .in("Id", colorIds))) {
            names.put(String.valueOf(value(c, "Id")), asString(value(c, "Name")));
        }
        return names;
    }

    default Map<String, Map<String, Object>> mapById(List<Map<String, Object>> rows) {
        Map<String, Map<String, Object>> map = new HashMap<>();
        for (Map<String, Object> r : rows) {
            Object id = value(r, "Id");
            if (id != null) {
                map.putIfAbsent(String.valueOf(id), r);
            }
        }
        return map;
    }

    default Map<String, List<Map<String, Object>>> groupBy(List<Map<String, Object>> rows, String key) {
        Map<String, List<Map<String, Object>>> map = new HashMap<>();
        for (Map<String, Object> r : rows) {
            Object v = value(r, key);
            if (v != null) {
                map.computeIfAbsent(String.valueOf(v), k -> new ArrayList<>()).add(r);
            }
        }
        return map;
    }

    default Set<String> collect(List<Map<String, Object>> rows, String key) {
        Set<String> set = new LinkedHashSet<>();
        for (Map<String, Object> r : rows) {
            Object v = value(r, key);
            if (v != null) {
                set.add(String.valueOf(v));
            }
        }
        return set;
    }

    /** MySQL 返回列名按别名/原样（大小写可能受驱动影响），按忽略大小写取值 */
    default Object value(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> en : row.entrySet()) {
            if (en.getKey() != null && en.getKey().equalsIgnoreCase(key)) {
                return en.getValue();
            }
        }
        return null;
    }

    default String asString(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    /** 等价 MySQL CONCAT(a, '(', b, ')')：任一为 NULL 则结果为 NULL */
    default String concatColorName(String name, String code) {
        if (name == null || code == null) {
            return null;
        }
        return name + "(" + code + ")";
    }
}
