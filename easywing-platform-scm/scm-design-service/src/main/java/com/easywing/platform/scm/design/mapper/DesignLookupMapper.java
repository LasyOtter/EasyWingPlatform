package com.easywing.platform.scm.design.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignMfgSizeLine;
import com.easywing.platform.scm.design.entity.DesignMfgTplMeasureLine;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import com.easywing.platform.scm.design.entity.DevBomLine;
import com.easywing.platform.scm.design.entity.ItemTechTplHeader;
import com.easywing.platform.scm.design.entity.LookupExt;
import com.easywing.platform.scm.design.entity.Sample;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.entity.TechAttr;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
import org.springframework.util.StringUtils;

/**
 * 设计域跨表查询 Mapper
 * <p>
 * 原实现以直接执行 SQL 的方式访问，这里把 join / 投影 / 动态条件查询统一收敛为
 * MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并（不再使用任何 SQL 注解）。
 * 本服务有实体的表走 BaseMapper / LambdaQueryWrapper（{@code this.selectList} / {@code this.selectCount}），
 * 跨服务表走 {@link QueryWrapper} + {@code this.selectMaps}，表名由 {@link Wrappers} 显式指定。
 * 返回 {@code Map} 的方法保留原有列别名（前端与测试依赖这些 key），
 * 必要时显式 {@code AS} 以保证大小写稳定。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface DesignLookupMapper extends BaseMapper<Design> {

    // ==================== BASE / VD / SYS ====================

    /** BASE_Color 存在性计数（原 requireColor） */
    default long countColorById(@Param("colorId") String colorId) {
        return LookupQuerySupport.count(
                LookupExt.Color.class, Wrappers.baseColor().eq("Id", colorId));
    }

    /** BASE_Color 名称（原 colorNameOf） */
    default String selectColorName(@Param("colorId") String colorId) {
        return firstStr(
                LookupQuerySupport.maps(
                        LookupExt.Color.class,
                        Wrappers.baseColor().select("Name AS Name").eq("Id", colorId)),
                "Name");
    }

    /** BASE_Color 完整行（原 BOM 颜色可用性校验），显式别名避免驱动大小写差异 */
    default Map<String, Object> selectColorById(@Param("colorId") String colorId) {
        Map<String, Object> row = one(LookupQuerySupport.maps(
                LookupExt.Color.class,
                Wrappers.baseColor()
                        .select("Id AS id", "Name AS name", "Code AS code", "IsEnabled AS isEnabled")
                        .eq("Id", colorId)));
        if (row == null) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", valueOf(row, "id"));
        out.put("name", valueOf(row, "name"));
        out.put("code", valueOf(row, "code"));
        out.put("isEnabled", valueOf(row, "isEnabled"));
        return out;
    }

    /** VD_Vendor 存在性计数（原 requireVendor） */
    default long countVendorById(@Param("vendorId") String vendorId) {
        return LookupQuerySupport.count(
                LookupExt.Vendor.class, Wrappers.vendor().eq("Id", vendorId));
    }

    /** SYS_Config 放行参数（原 addConfig） */
    default String selectConfigValue(@Param("paraCode") String paraCode) {
        return firstStr(
                LookupQuerySupport.maps(
                        LookupExt.Config.class,
                        Wrappers.config().select("ParaValue AS ParaValue").eq("ParaCode", paraCode)),
                "ParaValue");
    }

    // ==================== DS_Design ====================

    /**
     * 设计档案按 Id 查询（含 OrgId / OrganizationId，实体里没有这两列）。
     */
    default Map<String, Object> selectDesignById(@Param("dsId") String dsId) {
        Map<String, Object> row = one(LookupQuerySupport.maps(
                LookupExt.DesignRow.class,
                Wrappers.design()
                        .select(
                                "Id AS id",
                                "DesignCode AS designCode",
                                "OrgId AS orgId",
                                "OrganizationId AS organizationId")
                        .eq("Id", dsId)));
        if (row == null) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", valueOf(row, "id"));
        out.put("designCode", valueOf(row, "designCode"));
        out.put("orgId", valueOf(row, "orgId"));
        out.put("organizationId", valueOf(row, "organizationId"));
        return out;
    }

    /** 设计编号（原 designCodeOf） */
    default String selectDesignCodeById(@Param("dsId") String dsId) {
        return firstStr(
                LookupQuerySupport.maps(
                        LookupExt.DesignRow.class,
                        Wrappers.design().select("DesignCode AS DesignCode").eq("Id", dsId)),
                "DesignCode");
    }

    // ==================== 唯一性校验候选 ====================

    /** 开发 BOM 唯一性候选（原 validateUnique） */
    default List<Map<String, Object>> selectDevBomUniqueMatches(
            @Param("dsId") String dsId, @Param("colorId") String colorId, @Param("category") String category) {
        List<DevBomHeader> headers = LookupQuerySupport.list(
                DevBomHeader.class,
                new LambdaQueryWrapper<DevBomHeader>()
                        .select(DevBomHeader::getHeadId, DevBomHeader::getColorId)
                        .eq(DevBomHeader::getDsId, dsId)
                        .eq(DevBomHeader::getColorId, colorId)
                        .eq(DevBomHeader::getCategory, category));
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> colorNames = colorNameMap(Set.of(colorId));
        List<Map<String, Object>> out = new ArrayList<>(headers.size());
        for (DevBomHeader h : headers) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("headId", h.getHeadId());
            row.put("ColorName", colorNames.get(h.getColorId()));
            out.add(row);
        }
        return out;
    }

    /** 样衣工单唯一性候选（原 validateUniqueTriple） */
    default List<Map<String, Object>> selectSampleOrderUniqueMatches(
            @Param("dsId") String dsId, @Param("colorId") String colorId, @Param("category") String category) {
        List<SampleOrder> orders = LookupQuerySupport.list(
                SampleOrder.class,
                new LambdaQueryWrapper<SampleOrder>()
                        .eq(SampleOrder::getDsId, dsId)
                        .eq(SampleOrder::getColorId, colorId)
                        .eq(SampleOrder::getCategory, category));
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> dsIds = new LinkedHashSet<>();
        Set<String> colorIds = new LinkedHashSet<>();
        for (SampleOrder s : orders) {
            if (s.getDsId() != null) {
                dsIds.add(s.getDsId());
            }
            if (s.getColorId() != null) {
                colorIds.add(s.getColorId());
            }
        }
        Map<String, String> designCodes = new HashMap<>();
        if (!dsIds.isEmpty()) {
            for (Map<String, Object> d : LookupQuerySupport.maps(
                    LookupExt.DesignRow.class,
                    Wrappers.design()
                            .select("Id AS Id", "DesignCode AS DesignCode")
                            .in("Id", dsIds))) {
                designCodes.put(asString(valueOf(d, "Id")), asString(valueOf(d, "DesignCode")));
            }
        }
        Map<String, String> colorNames = colorNameMap(colorIds);
        List<Map<String, Object>> out = new ArrayList<>(orders.size());
        for (SampleOrder s : orders) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("DesignCode", designCodes.get(s.getDsId()));
            row.put("ColorName", colorNames.get(s.getColorId()));
            out.add(row);
        }
        return out;
    }

    /** 技术属性唯一性候选（原 validateUnique） */
    default List<Map<String, Object>> selectTechAttrUniqueMatches(
            @Param("dsId") String dsId, @Param("colorId") String colorId) {
        List<TechAttr> attrs = LookupQuerySupport.list(
                TechAttr.class,
                new LambdaQueryWrapper<TechAttr>()
                        .select(TechAttr::getId, TechAttr::getColorId)
                        .eq(TechAttr::getDsId, dsId)
                        .eq(TechAttr::getColorId, colorId));
        if (attrs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> colorNames = colorNameMap(Set.of(colorId));
        List<Map<String, Object>> out = new ArrayList<>(attrs.size());
        for (TechAttr t : attrs) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId());
            row.put("ColorName", colorNames.get(t.getColorId()));
            out.add(row);
        }
        return out;
    }

    // ==================== DS_ItemSkc / PO / 大货 BOM ====================

    /** 大货 SKC（原 guardBigGoodsReference 首条记录） */
    default Map<String, Object> selectItemSkc(@Param("dsId") String dsId, @Param("colorId") String colorId) {
        Map<String, Object> row = one(LookupQuerySupport.maps(
                LookupExt.ItemSkc.class,
                Wrappers.skc()
                        .select("Id AS id", "ItemSkc AS itemSkc")
                        .eq("DsId", dsId)
                        .eq("ColorId", colorId)));
        if (row == null) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", valueOf(row, "id"));
        out.put("itemSkc", valueOf(row, "itemSkc"));
        return out;
    }

    /** 大货 SKC 是否已下单 */
    default long countProductLineBySkc(@Param("itemSkcId") String itemSkcId) {
        return LookupQuerySupport.count(
                LookupExt.ProductLine.class, Wrappers.productLine().eq("ItemSkcId", itemSkcId));
    }

    /** 大货 SKC 首单预处理状态（原取第一条） */
    default List<String> selectAutoProductChangeStatus(@Param("itemSkcId") String itemSkcId) {
        List<Map<String, Object>> rows = LookupQuerySupport.maps(
                LookupExt.AutoProduct1.class,
                Wrappers.autoProduct().select("ChangeStatus AS ChangeStatus").eq("ItemSkcId", itemSkcId));
        List<String> out = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            out.add(asString(valueOf(r, "ChangeStatus")));
        }
        return out;
    }

    /** 启用的 SKC 计数（原 guardSkcEnabled） */
    default long countEnabledItemSkc(@Param("dsId") String dsId, @Param("colorId") String colorId) {
        return LookupQuerySupport.count(
                LookupExt.ItemSkc.class,
                Wrappers.skc().eq("DsId", dsId).eq("ColorId", colorId).eq("IsEnabled", 1));
    }

    /** SKC 总数（原 guardSkcEnabled） */
    default long countItemSkc(@Param("dsId") String dsId, @Param("colorId") String colorId) {
        return LookupQuerySupport.count(
                LookupExt.ItemSkc.class, Wrappers.skc().eq("DsId", dsId).eq("ColorId", colorId));
    }

    /** 大货 BOM 已提交计数（原 guardItemBomSubmitted，colorId 为空时不加条件） */
    default long countSubmittedItemBom(@Param("dsId") String dsId, @Param("colorId") String colorId) {
        Set<String> skcIds = selectSkcIds(dsId, colorId);
        if (skcIds.isEmpty()) {
            return 0L;
        }
        return LookupQuerySupport.count(
                LookupExt.ItemBomHeader.class,
                Wrappers.itemBomHeader().in("ItemSkcId", skcIds).in("AuditStatus", 1, 3));
    }

    /** 开发 BOM 已做颜色（原 GetCombobox_DsBomColors） */
    default List<Map<String, Object>> selectDevBomColors(@Param("dsId") String dsId) {
        List<DevBomHeader> headers = LookupQuerySupport.list(
                DevBomHeader.class,
                new LambdaQueryWrapper<DevBomHeader>()
                        .select(DevBomHeader::getColorId)
                        .eq(DevBomHeader::getDsId, dsId)
                        .isNotNull(DevBomHeader::getColorId));
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> colorIds = new LinkedHashSet<>();
        for (DevBomHeader h : headers) {
            if (h.getColorId() != null) {
                colorIds.add(h.getColorId());
            }
        }
        return colorOptions(colorIds);
    }

    /** 大货 BOM 已做颜色（原 GetCombobox_DsBomColor） */
    default List<Map<String, Object>> selectItemBomColors(@Param("dsId") String dsId) {
        Set<String> skcIds = selectSkcIds(dsId, null);
        if (skcIds.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> skcColor = new HashMap<>();
        for (Map<String, Object> skc : LookupQuerySupport.maps(
                LookupExt.ItemSkc.class,
                Wrappers.skc().select("Id AS Id", "ColorId AS ColorId").in("Id", skcIds))) {
            String colorId = asString(valueOf(skc, "ColorId"));
            if (colorId != null) {
                skcColor.put(asString(valueOf(skc, "Id")), colorId);
            }
        }
        if (skcColor.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> colorIds = new LinkedHashSet<>();
        for (Map<String, Object> h : LookupQuerySupport.maps(
                LookupExt.ItemBomHeader.class,
                Wrappers.itemBomHeader().select("ItemSkcId AS ItemSkcId").in("ItemSkcId", skcColor.keySet()))) {
            String colorId = skcColor.get(asString(valueOf(h, "ItemSkcId")));
            if (colorId != null) {
                colorIds.add(colorId);
            }
        }
        return colorOptions(colorIds);
    }

    // ==================== 尺码 / 模板明细 ====================

    /** 尺码头明细（原 DesignMfgSizeHeaderController.lines） */
    default List<Map<String, Object>> selectSizeLines(@Param("headId") String headId) {
        List<DesignMfgSizeLine> lines = LookupQuerySupport.list(
                DesignMfgSizeLine.class,
                new LambdaQueryWrapper<DesignMfgSizeLine>()
                        .eq(DesignMfgSizeLine::getHeadId, headId)
                        .orderByAsc(DesignMfgSizeLine::getRankNo));
        List<Map<String, Object>> out = new ArrayList<>(lines.size());
        for (DesignMfgSizeLine l : lines) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", l.getLineId());
            row.put("measurePart", l.getMeasurePart());
            row.put("measureMethod", l.getMeasureMethod());
            row.put("xsValue", l.getXSValue());
            row.put("sValue", l.getSValue());
            row.put("mValue", l.getMValue());
            row.put("lValue", l.getLValue());
            row.put("xlValue", l.getXLValue());
            row.put("xxlValue", l.getXXLValue());
            row.put("xxxlValue", l.getXXXLValue());
            row.put("xxxxlValue", l.getXXXXLValue());
            row.put("xxxxxlValue", l.getXXXXXLValue());
            row.put("fValue", l.getFValue());
            row.put("errorValue", l.getErrorValue());
            row.put("stepValue", l.getStepValue());
            row.put("stepValue2", l.getStepValue2());
            row.put("rankNo", l.getRankNo());
            row.put("remark", l.getRemark());
            row.put("createFrom", l.getCreateFrom());
            out.add(row);
        }
        return out;
    }

    /** 工艺尺寸模板明细（原 DesignMfgTplHeaderController.lines） */
    default List<Map<String, Object>> selectTplMeasureLines(@Param("headId") String headId) {
        List<DesignMfgTplMeasureLine> lines = LookupQuerySupport.list(
                DesignMfgTplMeasureLine.class,
                new LambdaQueryWrapper<DesignMfgTplMeasureLine>()
                        .eq(DesignMfgTplMeasureLine::getHeadId, headId)
                        .orderByAsc(DesignMfgTplMeasureLine::getRankNo));
        List<Map<String, Object>> out = new ArrayList<>(lines.size());
        for (DesignMfgTplMeasureLine l : lines) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", l.getLineId());
            row.put("headId", l.getHeadId());
            row.put("measurePart", l.getMeasurePart());
            row.put("measureMethod", l.getMeasureMethod());
            row.put("rankNo", l.getRankNo());
            row.put("remark", l.getRemark());
            out.add(row);
        }
        return out;
    }

    // ==================== 开发 BOM 打印 ====================

    /** 开发 BOM 打印明细（原 printData 的 join 查询） */
    default List<Map<String, Object>> selectBomPrintLines(@Param("headId") String headId) {
        List<DevBomLine> lines = LookupQuerySupport.list(
                DevBomLine.class, new LambdaQueryWrapper<DevBomLine>().eq(DevBomLine::getHeadId, headId));
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        // 保持原 ORDER BY dl.MtrCatagory, dl.UsePart（空值优先）
        lines.sort(Comparator.comparing(DevBomLine::getMtrCatagory, nullsFirstNatural())
                .thenComparing(DevBomLine::getUsePart, nullsFirstNatural()));

        Set<String> mtrCodeIds = new LinkedHashSet<>();
        Set<String> vdMtrIds = new LinkedHashSet<>();
        for (DevBomLine dl : lines) {
            if (dl.getMtrCodeId() != null) {
                mtrCodeIds.add(dl.getMtrCodeId());
            }
            if (dl.getVdMtrId() != null) {
                vdMtrIds.add(dl.getVdMtrId());
            }
        }
        // 物料编码 MTR_MaterielCode → 物料 MTR_Materiel
        Map<String, Map<String, Object>> mcById = new HashMap<>();
        Set<String> mtrIds = new LinkedHashSet<>();
        if (!mtrCodeIds.isEmpty()) {
            for (Map<String, Object> mc : LookupQuerySupport.maps(
                    LookupExt.MaterielCode.class,
                    Wrappers.materielCode()
                            .select("Id AS Id", "MtrId AS MtrId", "ItemName AS ItemName")
                            .in("Id", mtrCodeIds))) {
                mcById.put(asString(valueOf(mc, "Id")), mc);
                String mtrId = asString(valueOf(mc, "MtrId"));
                if (mtrId != null) {
                    mtrIds.add(mtrId);
                }
            }
        }
        Map<String, Map<String, Object>> mtrById = new HashMap<>();
        if (!mtrIds.isEmpty()) {
            for (Map<String, Object> mtr : LookupQuerySupport.maps(
                    LookupExt.Materiel.class,
                    Wrappers.materiel()
                            .select("Id AS Id", "MtrCode AS MtrCode", "MtrName AS MtrName", "MtrUnit AS MtrUnit")
                            .in("Id", mtrIds))) {
                mtrById.put(asString(valueOf(mtr, "Id")), mtr);
            }
        }
        // 供应商物料 MTR_VdMateriel → 供应商 VD_Vendor
        Map<String, Map<String, Object>> mvById = new HashMap<>();
        Set<String> vdIds = new LinkedHashSet<>();
        if (!vdMtrIds.isEmpty()) {
            for (Map<String, Object> mv : LookupQuerySupport.maps(
                    LookupExt.VdMateriel.class,
                    Wrappers.vdMateriel()
                            .select("Id AS Id", "VdId AS VdId", "VdColorCode AS VdColorCode")
                            .in("Id", vdMtrIds))) {
                mvById.put(asString(valueOf(mv, "Id")), mv);
                String vdId = asString(valueOf(mv, "VdId"));
                if (vdId != null) {
                    vdIds.add(vdId);
                }
            }
        }
        Map<String, Map<String, Object>> vendorById = new HashMap<>();
        if (!vdIds.isEmpty()) {
            for (Map<String, Object> v : LookupQuerySupport.maps(
                    LookupExt.Vendor.class,
                    Wrappers.vendor()
                            .select("Id AS Id", "VdShortName AS VdShortName")
                            .in("Id", vdIds))) {
                vendorById.put(asString(valueOf(v, "Id")), v);
            }
        }
        // 价格 CST_VdMtrPrice：VdMtrId 匹配 + PriceStatus=1 + DATE(NOW()) 在 [DATE(StartDate), DATE(EndDate)]
        Map<String, Map<String, Object>> priceByVdMtr = new HashMap<>();
        if (!vdMtrIds.isEmpty()) {
            LocalDate today = LocalDate.now();
            List<Map<String, Object>> prices = LookupQuerySupport.maps(
                    LookupExt.VdMtrPrice.class,
                    Wrappers.vdMtrPrice()
                            .select(
                                    "VdMtrId AS VdMtrId",
                                    "ItemPrice AS ItemPrice",
                                    "TaxPoint AS TaxPoint",
                                    "StartDate AS StartDate",
                                    "EndDate AS EndDate")
                            .in("VdMtrId", vdMtrIds)
                            .eq("PriceStatus", 1));
            for (Map<String, Object> p : prices) {
                LocalDate start = toLocalDate(valueOf(p, "StartDate"));
                LocalDate end = toLocalDate(valueOf(p, "EndDate"));
                if (start != null && end != null && !today.isBefore(start) && !today.isAfter(end)) {
                    priceByVdMtr.putIfAbsent(asString(valueOf(p, "VdMtrId")), p);
                }
            }
        }
        List<Map<String, Object>> out = new ArrayList<>(lines.size());
        for (DevBomLine dl : lines) {
            Map<String, Object> mc = dl.getMtrCodeId() == null ? null : mcById.get(dl.getMtrCodeId());
            Map<String, Object> mtr = null;
            if (mc != null) {
                String mtrId = asString(valueOf(mc, "MtrId"));
                mtr = mtrId == null ? null : mtrById.get(mtrId);
            }
            Map<String, Object> mv = dl.getVdMtrId() == null ? null : mvById.get(dl.getVdMtrId());
            Map<String, Object> v = null;
            if (mv != null) {
                String vdId = asString(valueOf(mv, "VdId"));
                v = vdId == null ? null : vendorById.get(vdId);
            }
            Map<String, Object> p = dl.getVdMtrId() == null ? null : priceByVdMtr.get(dl.getVdMtrId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("lineId", dl.getLineId());
            row.put("mtrCatagory", dl.getMtrCatagory());
            row.put("usePart", dl.getUsePart());
            row.put("useNum", dl.getUseNum());
            row.put("itemUseNum", dl.getItemUseNum());
            row.put("wastage", dl.getWastage());
            row.put("isEnabled", dl.getIsEnabled());
            row.put("itemCode", mtr == null ? null : valueOf(mtr, "MtrCode"));
            row.put("itemName", mtr == null ? null : valueOf(mtr, "MtrName"));
            row.put("mtrUnit", mtr == null ? null : valueOf(mtr, "MtrUnit"));
            row.put("colorName", mc == null ? null : valueOf(mc, "ItemName"));
            row.put("vdColorCode", mv == null ? null : valueOf(mv, "VdColorCode"));
            row.put("vdShortName", v == null ? null : valueOf(v, "VdShortName"));
            row.put("itemPrice", p == null ? null : valueOf(p, "ItemPrice"));
            row.put("taxPoint", p == null ? null : valueOf(p, "TaxPoint"));
            out.add(row);
        }
        return out;
    }

    // ==================== 工艺模板分页 ====================

    /** 工艺模板分页总数（原 ItemTechTplHeaderController.list 的 COUNT 子查询） */
    default long countTechTplHeaders(@Param("styleTypeDataId") String styleTypeDataId) {
        LambdaQueryWrapper<ItemTechTplHeader> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(styleTypeDataId)) {
            qw.eq(ItemTechTplHeader::getStyleTypeDataId, styleTypeDataId);
        }
        return LookupQuerySupport.count(ItemTechTplHeader.class, qw);
    }

    /** 工艺模板分页数据（回填品类描述 + 明细条数，保持原排序） */
    default List<Map<String, Object>> selectTechTplHeaders(
            @Param("styleTypeDataId") String styleTypeDataId, @Param("size") int size, @Param("offset") int offset) {
        LambdaQueryWrapper<ItemTechTplHeader> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(styleTypeDataId)) {
            qw.eq(ItemTechTplHeader::getStyleTypeDataId, styleTypeDataId);
        }
        qw.orderByDesc(ItemTechTplHeader::getCreateDate);
        List<ItemTechTplHeader> headers = LookupQuerySupport.list(ItemTechTplHeader.class, qw);
        List<ItemTechTplHeader> pageRows = slice(headers, size, offset);
        if (pageRows.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> styleTypeIds = new LinkedHashSet<>();
        Set<String> headIds = new LinkedHashSet<>();
        for (ItemTechTplHeader h : pageRows) {
            if (h.getStyleTypeDataId() != null) {
                styleTypeIds.add(h.getStyleTypeDataId());
            }
            if (h.getHeadId() != null) {
                headIds.add(h.getHeadId());
            }
        }
        Map<String, Map<String, Object>> styleById = new HashMap<>();
        if (!styleTypeIds.isEmpty()) {
            for (Map<String, Object> s : LookupQuerySupport.maps(
                    LookupExt.StyleTypeData.class,
                    Wrappers.styleTypeData()
                            .select("Id AS Id", "StyleType AS StyleType", "StyleTypeDesc AS StyleTypeDesc")
                            .in("Id", styleTypeIds))) {
                styleById.put(asString(valueOf(s, "Id")), s);
            }
        }
        // 明细条数：按 HeadId 分组内存计数
        Map<String, Long> lineCountByHead = new HashMap<>();
        if (!headIds.isEmpty()) {
            for (Map<String, Object> l : LookupQuerySupport.maps(
                    LookupExt.TechTplLine.class,
                    Wrappers.techTplLine().select("HeadId AS HeadId").in("HeadId", headIds))) {
                String headId = asString(valueOf(l, "HeadId"));
                if (headId != null) {
                    lineCountByHead.merge(headId, 1L, Long::sum);
                }
            }
        }
        List<Map<String, Object>> out = new ArrayList<>(pageRows.size());
        for (ItemTechTplHeader h : pageRows) {
            Map<String, Object> s = h.getStyleTypeDataId() == null ? null : styleById.get(h.getStyleTypeDataId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("headId", h.getHeadId());
            row.put("styleTypeDataId", h.getStyleTypeDataId());
            row.put("tplName", h.getTplName());
            row.put("remark", h.getRemark());
            row.put("styleType", s == null ? null : valueOf(s, "StyleType"));
            row.put("styleTypeDesc", s == null ? null : valueOf(s, "StyleTypeDesc"));
            row.put("createBy", h.getCreateBy());
            row.put("createDate", h.getCreateDate());
            row.put("lineCount", lineCountByHead.getOrDefault(h.getHeadId(), 0L));
            out.add(row);
        }
        return out;
    }

    // ==================== 样衣外发 / 样衣入库明细 ====================

    /** 样衣外发列表总数（原 SampleOrderController.putOut） */
    default long countPutOutOrders(@Param("designCodePattern") String designCodePattern) {
        LambdaQueryWrapper<SampleOrder> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(designCodePattern)) {
            Set<String> dsIds = designIdsByCodePattern(designCodePattern);
            if (dsIds.isEmpty()) {
                return 0L;
            }
            qw.in(SampleOrder::getDsId, dsIds);
        }
        return LookupQuerySupport.count(SampleOrder.class, qw);
    }

    /** 样衣外发列表数据（原 SampleOrderController.putOut 的多表回填） */
    default List<Map<String, Object>> selectPutOutOrders(
            @Param("designCodePattern") String designCodePattern,
            @Param("size") int size,
            @Param("offset") int offset) {
        LambdaQueryWrapper<SampleOrder> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(designCodePattern)) {
            Set<String> dsIds = designIdsByCodePattern(designCodePattern);
            if (dsIds.isEmpty()) {
                return new ArrayList<>();
            }
            qw.in(SampleOrder::getDsId, dsIds);
        }
        qw.orderByDesc(SampleOrder::getCreateDate);
        List<SampleOrder> orders = LookupQuerySupport.list(SampleOrder.class, qw);
        List<SampleOrder> pageRows = slice(orders, size, offset);
        if (pageRows.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> dsIds = new LinkedHashSet<>();
        Set<String> colorIds = new LinkedHashSet<>();
        Set<String> vdIds = new LinkedHashSet<>();
        for (SampleOrder so : pageRows) {
            if (so.getDsId() != null) {
                dsIds.add(so.getDsId());
            }
            if (so.getColorId() != null) {
                colorIds.add(so.getColorId());
            }
            if (so.getDevelopVdId() != null) {
                vdIds.add(so.getDevelopVdId());
            }
        }
        // DS_Design（实体缺 OrganizationId，走 Map 投影）
        Map<String, Map<String, Object>> designById = new HashMap<>();
        Set<Integer> orgIds = new LinkedHashSet<>();
        if (!dsIds.isEmpty()) {
            for (Map<String, Object> d : LookupQuerySupport.maps(
                    LookupExt.DesignRow.class,
                    Wrappers.design()
                            .select(
                                    "Id AS Id",
                                    "DesignCode AS DesignCode",
                                    "DesignYear AS DesignYear",
                                    "DesignSeason AS DesignSeason",
                                    "StyleType3 AS StyleType3",
                                    "SecOperCategory AS SecOperCategory",
                                    "DesignDate AS DesignDate",
                                    "IsEnabled AS IsEnabled",
                                    "OrganizationId AS OrganizationId")
                            .in("Id", dsIds))) {
                designById.put(asString(valueOf(d, "Id")), d);
                Integer orgId = intOf(valueOf(d, "OrganizationId"));
                if (orgId != null) {
                    orgIds.add(orgId);
                }
            }
        }
        Map<String, Map<String, Object>> colorById = new HashMap<>();
        if (!colorIds.isEmpty()) {
            for (Map<String, Object> c : LookupQuerySupport.maps(
                    LookupExt.Color.class,
                    Wrappers.baseColor()
                            .select("Id AS Id", "Name AS Name", "Code AS Code")
                            .in("Id", colorIds))) {
                colorById.put(asString(valueOf(c, "Id")), c);
            }
        }
        Map<String, Map<String, Object>> vdById = new HashMap<>();
        if (!vdIds.isEmpty()) {
            for (Map<String, Object> v : LookupQuerySupport.maps(
                    LookupExt.Vendor.class,
                    Wrappers.vendor()
                            .select("Id AS Id", "VdShortName AS VdShortName")
                            .in("Id", vdIds))) {
                vdById.put(asString(valueOf(v, "Id")), v);
            }
        }
        Map<Integer, String> orgNames = organizationNames(orgIds);
        List<Map<String, Object>> out = new ArrayList<>(pageRows.size());
        for (SampleOrder so : pageRows) {
            Map<String, Object> d = so.getDsId() == null ? null : designById.get(so.getDsId());
            Map<String, Object> c = so.getColorId() == null ? null : colorById.get(so.getColorId());
            Map<String, Object> vd = so.getDevelopVdId() == null ? null : vdById.get(so.getDevelopVdId());
            Integer orgId = d == null ? null : intOf(valueOf(d, "OrganizationId"));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", so.getId());
            row.put("orderNum", so.getOrderNum());
            row.put("dsId", so.getDsId());
            row.put("designCode", d == null ? null : valueOf(d, "DesignCode"));
            row.put("designYear", d == null ? null : valueOf(d, "DesignYear"));
            row.put("designSeason", d == null ? null : valueOf(d, "DesignSeason"));
            row.put("styleType3", d == null ? null : valueOf(d, "StyleType3"));
            row.put("secOperCategory", d == null ? null : valueOf(d, "SecOperCategory"));
            row.put("designDate", d == null ? null : valueOf(d, "DesignDate"));
            row.put("isEnabled", d == null ? null : valueOf(d, "IsEnabled"));
            row.put("colorId", so.getColorId());
            row.put("colorName", c == null ? null : valueOf(c, "Name"));
            row.put("colorCode", c == null ? null : valueOf(c, "Code"));
            row.put("status", so.getStatus());
            row.put("category", so.getCategory());
            row.put("sampleTime", so.getSampleTime());
            row.put("sampleNum", so.getSampleNum());
            row.put("reason", so.getReason());
            row.put("isMtrReady", so.getIsMtrReady());
            row.put("developType", so.getDevelopType());
            row.put("developVdId", so.getDevelopVdId());
            row.put("developVdShortName", vd == null ? null : valueOf(vd, "VdShortName"));
            row.put("completeDate", so.getCompleteDate());
            row.put("sampleRemark", so.getSampleRemark());
            row.put("doSampleRemark", so.getDoSampleRemark());
            row.put("organizationName", orgId == null ? null : orgNames.get(orgId));
            row.put("createBy", so.getCreateBy());
            row.put("createDate", so.getCreateDate());
            out.add(row);
        }
        return out;
    }

    /** 样衣入库明细分页数据（原 SampleServiceImpl.pageWithDetail） */
    default List<Map<String, Object>> selectSamplePageWithDetail(
            @Param("designCodePattern") String designCodePattern,
            @Param("sampleNoPattern") String sampleNoPattern,
            @Param("size") int size,
            @Param("offset") int offset) {
        LambdaQueryWrapper<Sample> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(designCodePattern)) {
            qw.apply("DesignCode LIKE {0}", designCodePattern);
        }
        if (StringUtils.hasText(sampleNoPattern)) {
            qw.apply("SampleNo LIKE {0}", sampleNoPattern);
        }
        qw.orderByDesc(Sample::getCreateDate);
        List<Sample> samples = LookupQuerySupport.list(Sample.class, qw);
        List<Sample> pageRows = slice(samples, size, offset);
        if (pageRows.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> orderIds = new LinkedHashSet<>();
        Set<String> colorIds = new LinkedHashSet<>();
        Set<String> warehouseIds = new LinkedHashSet<>();
        for (Sample s : pageRows) {
            if (s.getSampleOrderId() != null) {
                orderIds.add(s.getSampleOrderId());
            }
            if (s.getColorId() != null) {
                colorIds.add(s.getColorId());
            }
            if (s.getWarehouseId() != null) {
                warehouseIds.add(s.getWarehouseId());
            }
        }
        // 样衣工单 DS_SampleOrder（本服务实体）
        Map<String, SampleOrder> orderById = new HashMap<>();
        Set<String> dsIds = new LinkedHashSet<>();
        if (!orderIds.isEmpty()) {
            for (SampleOrder so : LookupQuerySupport.list(
                    SampleOrder.class, new LambdaQueryWrapper<SampleOrder>().in(SampleOrder::getId, orderIds))) {
                orderById.put(so.getId(), so);
                if (so.getDsId() != null) {
                    dsIds.add(so.getDsId());
                }
            }
        }
        Map<String, Map<String, Object>> designById = new HashMap<>();
        Set<Integer> orgIds = new LinkedHashSet<>();
        if (!dsIds.isEmpty()) {
            for (Map<String, Object> d : LookupQuerySupport.maps(
                    LookupExt.DesignRow.class,
                    Wrappers.design()
                            .select(
                                    "Id AS Id",
                                    "DesignYear AS DesignYear",
                                    "DesignSeason AS DesignSeason",
                                    "OrganizationId AS OrganizationId")
                            .in("Id", dsIds))) {
                designById.put(asString(valueOf(d, "Id")), d);
                Integer orgId = intOf(valueOf(d, "OrganizationId"));
                if (orgId != null) {
                    orgIds.add(orgId);
                }
            }
        }
        Map<String, Map<String, Object>> colorById = new HashMap<>();
        if (!colorIds.isEmpty()) {
            for (Map<String, Object> c : LookupQuerySupport.maps(
                    LookupExt.Color.class,
                    Wrappers.baseColor()
                            .select("Id AS Id", "Name AS Name", "Code AS Code")
                            .in("Id", colorIds))) {
                colorById.put(asString(valueOf(c, "Id")), c);
            }
        }
        Map<String, Map<String, Object>> warehouseById = new HashMap<>();
        if (!warehouseIds.isEmpty()) {
            for (Map<String, Object> w : LookupQuerySupport.maps(
                    LookupExt.Warehouse.class,
                    Wrappers.warehouse()
                            .select("Id AS Id", "WarehouseName AS WarehouseName")
                            .in("Id", warehouseIds))) {
                warehouseById.put(asString(valueOf(w, "Id")), w);
            }
        }
        Map<Integer, String> orgNames = organizationNames(orgIds);
        List<Map<String, Object>> out = new ArrayList<>(pageRows.size());
        for (Sample s : pageRows) {
            SampleOrder so = s.getSampleOrderId() == null ? null : orderById.get(s.getSampleOrderId());
            Map<String, Object> d = so == null || so.getDsId() == null ? null : designById.get(so.getDsId());
            Integer orgId = d == null ? null : intOf(valueOf(d, "OrganizationId"));
            Map<String, Object> c = s.getColorId() == null ? null : colorById.get(s.getColorId());
            Map<String, Object> w = s.getWarehouseId() == null ? null : warehouseById.get(s.getWarehouseId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("sampleNo", s.getSampleNo());
            row.put("sampleSource", s.getSampleSource());
            row.put("sampleCategory", s.getSampleCategory());
            row.put("sampleOrderId", s.getSampleOrderId());
            row.put("designCode", s.getDesignCode());
            row.put("colorId", s.getColorId());
            row.put("colorName", c == null ? null : valueOf(c, "Name"));
            row.put("colorCode", c == null ? null : valueOf(c, "Code"));
            row.put("styleType1", s.getStyleType1());
            row.put("styleType2", s.getStyleType2());
            row.put("styleType3", s.getStyleType3());
            row.put("warehouseId", s.getWarehouseId());
            row.put("warehouseName", w == null ? null : valueOf(w, "WarehouseName"));
            row.put("sampleStatus", s.getSampleStatus());
            row.put("remark", s.getRemark());
            row.put("orderNum", so == null ? null : so.getOrderNum());
            row.put("orderStatus", so == null ? null : so.getStatus());
            row.put("orderCategory", so == null ? null : so.getCategory());
            row.put("designYear", d == null ? null : valueOf(d, "DesignYear"));
            row.put("designSeason", d == null ? null : valueOf(d, "DesignSeason"));
            row.put("organizationName", orgId == null ? null : orgNames.get(orgId));
            row.put("createBy", s.getCreateBy());
            row.put("createDate", s.getCreateDate());
            row.put("modifyBy", s.getModifyBy());
            row.put("modifyDate", s.getModifyDate());
            out.add(row);
        }
        return out;
    }

    // ==================== 内部 helper（全部单表 Wrapper） ====================

    /** 取第一条（兼容 null / 空列表） */
    default Map<String, Object> one(List<Map<String, Object>> rows) {
        return rows == null || rows.isEmpty() ? null : rows.get(0);
    }

    /** 取首行指定列（String） */
    default String firstStr(List<Map<String, Object>> rows, String key) {
        Map<String, Object> row = one(rows);
        return row == null ? null : asString(valueOf(row, key));
    }

    /** 内存分页：按 size/offset 截取（兼容负值与越界） */
    default <T> List<T> slice(List<T> list, int size, int offset) {
        if (list == null || list.isEmpty() || size <= 0) {
            return new ArrayList<>();
        }
        int from = Math.max(0, Math.min(offset, list.size()));
        int to = Math.max(from, Math.min(from + size, list.size()));
        return from >= to ? new ArrayList<>() : new ArrayList<>(list.subList(from, to));
    }

    /** 颜色 Id 集合 → [{colorId, colorFullName=CONCAT(Name,'(',Code,')')}] */
    default List<Map<String, Object>> colorOptions(Set<String> colorIds) {
        if (colorIds == null || colorIds.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Map<String, Object>> colorById = new HashMap<>();
        for (Map<String, Object> c : LookupQuerySupport.maps(
                LookupExt.Color.class,
                Wrappers.baseColor()
                        .select("Id AS Id", "Name AS Name", "Code AS Code")
                        .in("Id", colorIds))) {
            colorById.put(asString(valueOf(c, "Id")), c);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (String colorId : colorIds) {
            Map<String, Object> c = colorById.get(colorId);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("colorId", colorId);
            row.put("colorFullName", concatColorName(c));
            out.add(row);
        }
        return out;
    }

    /** 颜色 Id → Name */
    default Map<String, String> colorNameMap(Set<String> colorIds) {
        Map<String, String> out = new HashMap<>();
        if (colorIds == null || colorIds.isEmpty()) {
            return out;
        }
        for (Map<String, Object> c : LookupQuerySupport.maps(
                LookupExt.Color.class,
                Wrappers.baseColor().select("Id AS Id", "Name AS Name").in("Id", colorIds))) {
            out.put(asString(valueOf(c, "Id")), asString(valueOf(c, "Name")));
        }
        return out;
    }

    /** 组织 Id → OrganizationName */
    default Map<Integer, String> organizationNames(Set<Integer> orgIds) {
        Map<Integer, String> out = new HashMap<>();
        if (orgIds == null || orgIds.isEmpty()) {
            return out;
        }
        for (Map<String, Object> o : LookupQuerySupport.maps(
                LookupExt.Organization.class,
                Wrappers.organization()
                        .select("OrganizationId AS OrganizationId", "OrganizationName AS OrganizationName")
                        .in("OrganizationId", orgIds))) {
            Integer id = intOf(valueOf(o, "OrganizationId"));
            if (id != null) {
                out.put(id, asString(valueOf(o, "OrganizationName")));
            }
        }
        return out;
    }

    /** DS_ItemSkc 满足 DsId (+ ColorId) 的 Id 集合 */
    default Set<String> selectSkcIds(String dsId, String colorId) {
        QueryWrapper<LookupExt.ItemSkc> qw = Wrappers.skc().select("Id AS Id").eq("DsId", dsId);
        if (StringUtils.hasText(colorId)) {
            qw.eq("ColorId", colorId);
        }
        Set<String> out = new LinkedHashSet<>();
        for (Map<String, Object> skc : LookupQuerySupport.maps(LookupExt.ItemSkc.class, qw)) {
            out.add(asString(valueOf(skc, "Id")));
        }
        return out;
    }

    /** DS_Design.DesignCode LIKE pattern 的 Id 集合 */
    default Set<String> designIdsByCodePattern(String designCodePattern) {
        Set<String> out = new LinkedHashSet<>();
        for (Map<String, Object> d : LookupQuerySupport.maps(
                LookupExt.DesignRow.class,
                Wrappers.design().select("Id AS Id").apply("DesignCode LIKE {0}", designCodePattern))) {
            out.add(asString(valueOf(d, "Id")));
        }
        return out;
    }

    /** CONCAT(Name,'(',Code,')') */
    default String concatColorName(Map<String, Object> color) {
        if (color == null) {
            return null;
        }
        String name = asString(valueOf(color, "Name"));
        String code = asString(valueOf(color, "Code"));
        return (name == null ? "" : name) + "(" + (code == null ? "" : code) + ")";
    }

    /** Date/Timestamp/LocalDateTime 等转 LocalDate */
    default LocalDate toLocalDate(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof LocalDateTime ldt) {
            return ldt.toLocalDate();
        }
        if (v instanceof LocalDate ld) {
            return ld;
        }
        if (v instanceof java.sql.Date d) {
            return d.toLocalDate();
        }
        if (v instanceof Timestamp ts) {
            return ts.toLocalDateTime().toLocalDate();
        }
        if (v instanceof java.util.Date d) {
            return new Timestamp(d.getTime()).toLocalDateTime().toLocalDate();
        }
        return null;
    }

    /** 大小写无关读取 Map 值 */
    default Object valueOf(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> en : row.entrySet()) {
            if (key.equalsIgnoreCase(en.getKey())) {
                return en.getValue();
            }
        }
        return null;
    }

    default String asString(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    default Integer intOf(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
            return null;
        }
        return Integer.valueOf(s);
    }

    /** null 优先的自然序 Comparator（对齐 MySQL ORDER BY 默认 NULL 最小） */
    default <T extends Comparable<? super T>> Comparator<T> nullsFirstNatural() {
        return Comparator.nullsFirst(Comparator.naturalOrder());
    }

    /** 单表 QueryWrapper（实体 @TableName 指定表名） */
    final class Wrappers {
        static QueryWrapper<LookupExt.Color> baseColor() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.Vendor> vendor() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.Config> config() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.DesignRow> design() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.ItemSkc> skc() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.ItemBomHeader> itemBomHeader() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.ProductLine> productLine() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.AutoProduct1> autoProduct() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.MaterielCode> materielCode() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.Materiel> materiel() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.VdMateriel> vdMateriel() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.VdMtrPrice> vdMtrPrice() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.StyleTypeData> styleTypeData() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.TechTplLine> techTplLine() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.Organization> organization() {
            return new QueryWrapper<>();
        }

        static QueryWrapper<LookupExt.Warehouse> warehouse() {
            return new QueryWrapper<>();
        }

        private Wrappers() {}
    }
}
