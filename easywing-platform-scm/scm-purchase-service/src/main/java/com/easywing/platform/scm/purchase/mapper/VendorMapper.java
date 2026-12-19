package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.purchase.entity.Vendor;
import com.easywing.platform.scm.purchase.entity.VendorSum;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 供应商管理 Mapper
 * <p>
 * 原注解式 SQL 已全部改为 MyBatis-Plus 单表 Wrapper 查询 + Java 内存合并：
 * 本服务实体（{@link Vendor} / {@link VendorSum}）走 {@code this.selectList(LambdaQueryWrapper)}；
 * 跨服务表（BASE_Region / BASE_ComDataHeader / SYS_Config）通过 {@code Db.getMap / Db.listMaps / Db.list}
 * 指定表名后查询，返回 {@code Map} 的方法保持原有列别名。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface VendorMapper extends BaseMapper<Vendor> {

    /** 面辅料商月采购限额清单限定的三类供应商类型 */
    List<String> MONTHLY_LIMIT_VD_TYPES = List.of(
            "B5CF4ADA-DDD9-43C0-91AB-0C8BEE6B1348",
            "3CDEB0F3-498E-4BDA-AEA0-2B055688F6FD",
            "E52B10F2-232E-41CD-8A30-C49E6F5F0941");

    /** 面辅料商限额配置参数编码 */
    String CONFIG_CODE_MTR_VD_REVIEW = "VD_MTRVD_REVIEW_STATUS";

    /**
     * 生产商产能清单（原 {@code PDC/VdCapacity/_Data}）：VdType 固定为生产商 GUID，关键字可空。
     */
    default List<Map<String, Object>> selectProductionCapacities(
            @Param("vdType") String vdType, @Param("keyword") String keyword) {
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(
                Vendor::getId,
                Vendor::getVdShortName,
                Vendor::getVdName,
                Vendor::getMthCapacityAvg,
                Vendor::getDayCapacityAvg,
                Vendor::getDayCapacityAvgUpRatio);
        qw.eq(Vendor::getVdType, vdType);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Vendor::getVdShortName, keyword).or().like(Vendor::getVdName, keyword));
        }
        qw.orderByAsc(Vendor::getVdShortName);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Vendor v : this.selectList(qw)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", v.getId());
            row.put("vdShortName", v.getVdShortName());
            row.put("vdName", v.getVdName());
            row.put("mthCapacityAvg", v.getMthCapacityAvg());
            row.put("dayCapacityAvg", v.getDayCapacityAvg());
            row.put("dayCapacityAvgUpRatio", v.getDayCapacityAvgUpRatio());
            rows.add(row);
        }
        return rows;
    }

    /**
     * 生产商质检代码清单（原 {@code PDC/VdQcCode/_Data}）：VdType 固定为生产商 GUID，关键字可空。
     */
    default List<Map<String, Object>> selectQcCodes(@Param("vdType") String vdType, @Param("keyword") String keyword) {
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(Vendor::getId, Vendor::getVdShortName, Vendor::getQcNo, Vendor::getQcCode);
        qw.eq(Vendor::getVdType, vdType);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Vendor::getVdShortName, keyword).or().like(Vendor::getQcCode, keyword));
        }
        qw.orderByAsc(Vendor::getVdShortName);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Vendor v : this.selectList(qw)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", v.getId());
            row.put("vdShortName", v.getVdShortName());
            row.put("qcNo", v.getQcNo());
            row.put("qcCode", v.getQcCode());
            rows.add(row);
        }
        return rows;
    }

    /**
     * 供应商常用信息修改列表（原 {@code PDC/VdMerchandiser/_Data}），回填省份/城市名称。
     *
     * @param keyword 关键字为空不过滤，保持原查询所有列别名与 ORDER BY 不变
     */
    default List<Map<String, Object>> selectMerchandiserInfo(@Param("keyword") String keyword) {
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(
                Vendor::getId,
                Vendor::getVdCodeOld,
                Vendor::getVdShortName,
                Vendor::getVdCategory,
                Vendor::getIsEnabled,
                Vendor::getSalesman,
                Vendor::getPosition,
                Vendor::getMobilePhone,
                Vendor::getPhone,
                Vendor::getBuyer,
                Vendor::getMerchandiser,
                Vendor::getQC,
                Vendor::getDeveloper,
                Vendor::getProvinceId,
                Vendor::getCityId,
                Vendor::getAddr,
                Vendor::getBeginYueJieDate,
                Vendor::getBeginKaiPiaoDate,
                Vendor::getMtrVdLevel,
                Vendor::getIngredientPhCheckBy);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Vendor::getVdShortName, keyword).or().like(Vendor::getVdCodeOld, keyword));
        }
        qw.orderByAsc(Vendor::getVdShortName);
        List<Vendor> vendors = this.selectList(qw);

        // 回填省/市名称：单表查 BASE_Region（跨服务表，走 Db）
        List<Integer> regionIds = new ArrayList<>();
        for (Vendor v : vendors) {
            if (v.getProvinceId() != null) {
                regionIds.add(v.getProvinceId());
            }
            if (v.getCityId() != null) {
                regionIds.add(v.getCityId());
            }
        }
        Map<Integer, String> regionNameById = new HashMap<>();
        if (!regionIds.isEmpty()) {
            List<Map<String, Object>> regions =
                    com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                            new QueryWrapper<Map<String, Object>>()
                                    .select("Id AS Id", "region_name AS regionName")
                                    .in("Id", regionIds));
            for (Map<String, Object> r : regions) {
                Object id = ciGet(r, "Id");
                Object name = ciGet(r, "regionName");
                if (id != null) {
                    regionNameById.put(toInt(id), name == null ? null : String.valueOf(name));
                }
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Vendor vd : vendors) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", vd.getId());
            row.put("vdCode", vd.getVdCodeOld());
            row.put("vdShortName", vd.getVdShortName());
            row.put("vdCategory", vd.getVdCategory());
            row.put("isEnabled", vd.getIsEnabled());
            row.put("salesman", vd.getSalesman());
            row.put("position", vd.getPosition());
            row.put("mobilePhone", vd.getMobilePhone());
            row.put("phone", vd.getPhone());
            row.put("buyer", vd.getBuyer());
            row.put("merchandiser", vd.getMerchandiser());
            row.put("qc", vd.getQC());
            row.put("developer", vd.getDeveloper());
            row.put("provinceId", vd.getProvinceId());
            row.put("provinceName", vd.getProvinceId() == null ? null : regionNameById.get(vd.getProvinceId()));
            row.put("cityId", vd.getCityId());
            row.put("cityName", vd.getCityId() == null ? null : regionNameById.get(vd.getCityId()));
            row.put("addr", vd.getAddr());
            row.put("beginYueJieDate", vd.getBeginYueJieDate());
            row.put("beginKaiPiaoDate", vd.getBeginKaiPiaoDate());
            row.put("mtrVdLevel", vd.getMtrVdLevel());
            row.put("ingredientPhCheckBy", vd.getIngredientPhCheckBy());
            rows.add(row);
        }
        return rows;
    }

    /**
     * 修改供应商常用信息时回读旧等级（原 {@code SELECT Id, MtrVdLevel FROM VD_Vendor WHERE Id = ?}）。
     */
    default List<Map<String, Object>> selectMtrVdLevelById(@Param("id") String id) {
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(Vendor::getId, Vendor::getMtrVdLevel);
        qw.eq(Vendor::getId, id);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Vendor v : this.selectList(qw)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("Id", v.getId());
            row.put("MtrVdLevel", v.getMtrVdLevel());
            rows.add(row);
        }
        return rows;
    }

    /**
     * 按「省份ID + 城市名」定位城市 Id（原 {@code BASE.Region.GetIDByName}），找不到时返回空列表。
     */
    default List<Map<String, Object>> selectRegionIdByNameAndParent(
            @Param("cityName") String cityName, @Param("provinceId") String provinceId) {
        List<Map<String, Object>> regions = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select("Id AS Id")
                        .eq("region_name", cityName)
                        .eq("parent_id", provinceId));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : regions) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("Id", ciGet(r, "Id"));
            rows.add(row);
        }
        return rows;
    }

    /**
     * 修改供应商常用信息（原 {@code PDC/VdMerchandiser/_Edit}）：整体 SET + NOW() 更新 ModifyDate。
     * <p>参数顺序与原 JDBC update 占位符一致；{@code enabled} 为可空 Boolean。
     */
    @Update(
            """
            UPDATE VD_Vendor SET
                   IsEnabled = #{isEnabled}, Salesman = #{salesman}, Position = #{position}, MobilePhone = #{mobilePhone},
                   Phone = #{phone}, Buyer = #{buyer}, Merchandiser = #{merchandiser}, Developer = #{developer},
                   QC = #{qc}, IngredientPhCheckBy = #{ingredientPhCheckBy}, ProvinceId = #{provinceId},
                   CityId = #{cityId}, Addr = #{addr}, BeginYueJieDate = #{beginYueJieDate},
                   BeginKaiPiaoDate = #{beginKaiPiaoDate}, MtrVdLevel = #{mtrVdLevel}, ModifyDate = NOW()
             WHERE Id = #{id}
            """)
    int updateMerchandiserInfo(
            @Param("id") String id,
            @Param("isEnabled") Boolean isEnabled,
            @Param("salesman") String salesman,
            @Param("position") String position,
            @Param("mobilePhone") String mobilePhone,
            @Param("phone") String phone,
            @Param("buyer") String buyer,
            @Param("merchandiser") String merchandiser,
            @Param("developer") String developer,
            @Param("qc") String qc,
            @Param("ingredientPhCheckBy") String ingredientPhCheckBy,
            @Param("provinceId") Integer provinceId,
            @Param("cityId") Integer cityId,
            @Param("addr") String addr,
            @Param("beginYueJieDate") LocalDateTime beginYueJieDate,
            @Param("beginKaiPiaoDate") LocalDateTime beginKaiPiaoDate,
            @Param("mtrVdLevel") String mtrVdLevel);

    /**
     * 面辅料商采购限额配置是否开启（原 {@code COUNT(*) > 0} 判定）。
     */
    default int countMonthlyPoLimitEnabled() {
        long cnt = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>count(
                new QueryWrapper<Map<String, Object>>()
                        .eq("ParaCode", CONFIG_CODE_MTR_VD_REVIEW)
                        .eq("ParaValue4", "1"));
        return (int) cnt;
    }

    /**
     * 面辅料商月采购限额清单（原 {@code PDC/MtrCapacityMonth/_Data}）。
     * <p>limitEnabled=true 时默认限额取 SYS_Config.ParaValue5；列名别名与超额判定 CASE 保持原样。
     */
    default List<Map<String, Object>> selectMonthlyPoLimits(
            @Param("limitEnabled") boolean limitEnabled, @Param("keyword") String keyword) {
        // 默认限额：读 Sys_Config.ParaValue5（参数缺失时为空）
        Double defLimit = null;
        if (limitEnabled) {
            Map<String, Object> cfg = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>getMap(
                    new QueryWrapper<Map<String, Object>>()
                            .select("ParaValue5 AS ParaValue5")
                            .eq("ParaCode", CONFIG_CODE_MTR_VD_REVIEW)
                            .orderByAsc("Id"));
            if (cfg != null) {
                defLimit = toDecimal(ciGet(cfg, "ParaValue5"));
            }
        }

        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(
                Vendor::getId,
                Vendor::getVdShortName,
                Vendor::getMthCapacityAvgOfMtrPoAmt,
                Vendor::getMthCapacityAvgOfMtrPoAmtRemark,
                Vendor::getMthCapacityAvgOfMtrPoAmtUpRatio,
                Vendor::getMtrVdLevel);
        qw.in(Vendor::getVdType, MONTHLY_LIMIT_VD_TYPES);
        if (keyword != null && !keyword.isEmpty()) {
            qw.like(Vendor::getVdShortName, keyword);
        }
        qw.orderByAsc(Vendor::getVdShortName);
        List<Vendor> vendors = this.selectList(qw);

        // 汇总表 VD_VendorSum：按 VdId 取 MtrPoAmtTotalCurM（LEFT JOIN + 取首条）
        List<String> vdIds = new ArrayList<>();
        for (Vendor v : vendors) {
            if (v.getId() != null) {
                vdIds.add(v.getId());
            }
        }
        Map<String, Double> curMByVdId = new HashMap<>();
        if (!vdIds.isEmpty()) {
            List<VendorSum> sums =
                    com.baomidou.mybatisplus.extension.toolkit.Db.list(new LambdaQueryWrapper<VendorSum>()
                            .select(VendorSum::getVdId, VendorSum::getMtrPoAmtTotalCurM)
                            .in(VendorSum::getVdId, vdIds));
            for (VendorSum vs : sums) {
                if (vs.getVdId() != null) {
                    curMByVdId.putIfAbsent(vs.getVdId(), vs.getMtrPoAmtTotalCurM());
                }
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Vendor vd : vendors) {
            Double curM = curMByVdId.get(vd.getId());
            Double avg = vd.getMthCapacityAvgOfMtrPoAmt() == null
                    ? null
                    : vd.getMthCapacityAvgOfMtrPoAmt().doubleValue();
            Double upRatio =
                    vd.getMthCapacityAvgOfMtrPoAmtUpRatio() == null ? 0d : vd.getMthCapacityAvgOfMtrPoAmtUpRatio();
            // COALESCE(vd.avg, defLimit)
            Double coalesceAvg = avg != null ? avg : defLimit;
            boolean over = false;
            if (limitEnabled && coalesceAvg != null) {
                double cur = curM == null ? 0d : curM;
                double limit = coalesceAvg + (avg != null ? avg : 0d) * upRatio / 100d;
                over = cur >= limit;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", vd.getId());
            row.put("vdShortName", vd.getVdShortName());
            row.put("mthCapacityAvgOfMtrPoAmt", vd.getMthCapacityAvgOfMtrPoAmt());
            row.put("mthCapacityAvgOfMtrPoAmtRemark", vd.getMthCapacityAvgOfMtrPoAmtRemark());
            row.put("mthCapacityAvgOfMtrPoAmtUpRatio", vd.getMthCapacityAvgOfMtrPoAmtUpRatio());
            row.put("mtrVdLevel", vd.getMtrVdLevel());
            row.put("mtrPoAmtTotalCurM", curM);
            row.put("mthCapacityAvgOfMtrPoAmtDef", defLimit);
            row.put("isMthCapacityOverText", over ? "是" : "否");
            rows.add(row);
        }
        return rows;
    }

    /**
     * 按类型名称解析供应商类型编码集合（原 {@code CHARINDEX(@VdType, AttVal1) > 0} 模糊匹配）。
     * <p>明细行 = HeadCode 非空；Name 或 AttVal1 含类型名即命中。
     */
    default List<String> selectVdTypeIds(@Param("vdTypeName") String vdTypeName) {
        List<Map<String, Object>> rows = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select("Code AS Code")
                        .isNotNull("HeadCode")
                        .ne("HeadCode", "")
                        .isNotNull("Code")
                        .ne("Code", "")
                        .and(w -> w.like("Name", vdTypeName).or().like("AttVal1", vdTypeName)));
        List<String> codes = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            Object code = ciGet(r, "Code");
            if (code != null) {
                codes.add(String.valueOf(code));
            }
        }
        return codes;
    }

    /**
     * 供应商档案三视图分页总数（与 {@link #selectVendorPage} 同条件）。
     * <p>{@code typeIds} 为空表示不过滤类型；{@code hasTypeFilter} 为 true 且 typeIds 为空时强制空结果（原 AND 1=0）。
     */
    default long countVendorPage(
            @Param("hasTypeFilter") boolean hasTypeFilter,
            @Param("typeIds") List<String> typeIds,
            @Param("keyword") String keyword) {
        if (hasTypeFilter && (typeIds == null || typeIds.isEmpty())) {
            return 0L;
        }
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        if (hasTypeFilter) {
            qw.in(Vendor::getVdType, typeIds);
        }
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Vendor::getVdShortName, keyword)
                    .or()
                    .like(Vendor::getVdName, keyword)
                    .or()
                    .like(Vendor::getVdCodeOld, keyword));
        }
        return this.selectCount(qw);
    }

    /**
     * 供应商档案三视图分页行（原三视图共用 SQL，列别名保持原样）。
     */
    default List<Map<String, Object>> selectVendorPage(
            @Param("hasTypeFilter") boolean hasTypeFilter,
            @Param("typeIds") List<String> typeIds,
            @Param("keyword") String keyword,
            @Param("size") int size,
            @Param("offset") int offset) {
        if (hasTypeFilter && (typeIds == null || typeIds.isEmpty())) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(
                Vendor::getId,
                Vendor::getVdCodeOld,
                Vendor::getVdName,
                Vendor::getVdShortName,
                Vendor::getVdType,
                Vendor::getProvinceId,
                Vendor::getCityId,
                Vendor::getAddr,
                Vendor::getMerchandiser,
                Vendor::getQC,
                Vendor::getMthCapacityAvg,
                Vendor::getDayCapacityAvg,
                Vendor::getQcNo,
                Vendor::getQcCode,
                Vendor::getIsEnabled);
        if (hasTypeFilter) {
            qw.in(Vendor::getVdType, typeIds);
        }
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Vendor::getVdShortName, keyword)
                    .or()
                    .like(Vendor::getVdName, keyword)
                    .or()
                    .like(Vendor::getVdCodeOld, keyword));
        }
        qw.orderByAsc(Vendor::getVdShortName);
        List<Vendor> all = this.selectList(qw);
        // 内存分页（原 SQL LIMIT #{size} OFFSET #{offset}）
        int from = Math.max(offset, 0);
        int to = Math.min(from + Math.max(size, 0), all.size());
        List<Map<String, Object>> rows = new ArrayList<>();
        if (from < to) {
            for (Vendor vd : all.subList(from, to)) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", vd.getId());
                row.put("vdCode", vd.getVdCodeOld());
                row.put("vdName", vd.getVdName());
                row.put("vdShortName", vd.getVdShortName());
                row.put("vdType", vd.getVdType());
                row.put("provinceId", vd.getProvinceId());
                row.put("cityId", vd.getCityId());
                row.put("addr", vd.getAddr());
                row.put("merchandiser", vd.getMerchandiser());
                row.put("qc", vd.getQC());
                row.put("mthCapacityAvg", vd.getMthCapacityAvg());
                row.put("dayCapacityAvg", vd.getDayCapacityAvg());
                row.put("qcNo", vd.getQcNo());
                row.put("qcCode", vd.getQcCode());
                row.put("isEnabled", vd.getIsEnabled());
                rows.add(row);
            }
        }
        return rows;
    }

    /** 类型名称回填：公共数据明细行的 Code -> Name 映射（原逐行类型名回填查询）。 */
    default List<Map<String, Object>> selectAllVdTypeNameMap() {
        List<Map<String, Object>> rows = com.baomidou.mybatisplus.extension.toolkit.Db.<Map<String, Object>>listMaps(
                new QueryWrapper<Map<String, Object>>()
                        .select("Code AS Code", "Name AS Name")
                        .isNotNull("HeadCode")
                        .ne("HeadCode", "")
                        .isNotNull("Code")
                        .ne("Code", ""));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("Code", ciGet(r, "Code"));
            row.put("Name", ciGet(r, "Name"));
            out.add(row);
        }
        return out;
    }

    /**
     * 供应商下拉选项（原 {@code VD/Vendor_Select}、{@code GetVdComboInfo}），最多 500 条。
     * <p>vdInfo 由 CONCAT(编码, '_', 简称) 生成，列别名保持原样。
     */
    default List<Map<String, Object>> selectVendorOptions(
            @Param("hasTypeFilter") boolean hasTypeFilter,
            @Param("typeIds") List<String> typeIds,
            @Param("keyword") String keyword) {
        if (hasTypeFilter && (typeIds == null || typeIds.isEmpty())) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Vendor> qw = new LambdaQueryWrapper<>();
        qw.select(Vendor::getId, Vendor::getVdCodeOld, Vendor::getVdShortName, Vendor::getVdType);
        // IFNULL(IsEnabled, 1) = 1 等价于 IsEnabled = 1 OR IsEnabled IS NULL
        qw.and(w -> w.eq(Vendor::getIsEnabled, 1).or().isNull(Vendor::getIsEnabled));
        if (hasTypeFilter) {
            qw.in(Vendor::getVdType, typeIds);
        }
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Vendor::getVdShortName, keyword).or().like(Vendor::getVdName, keyword));
        }
        qw.orderByAsc(Vendor::getVdShortName);
        List<Vendor> all = this.selectList(qw);
        int limit = Math.min(500, all.size());
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Vendor vd : all.subList(0, limit)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", vd.getId());
            String code = vd.getVdCodeOld() == null ? "" : vd.getVdCodeOld();
            String shortName = vd.getVdShortName() == null ? "" : vd.getVdShortName();
            row.put("vdInfo", code + "_" + shortName);
            row.put("vdShortName", vd.getVdShortName());
            row.put("vdType", vd.getVdType());
            rows.add(row);
        }
        return rows;
    }

    // ==================== 内部工具 ====================

    /** 不区分大小写读取 Map 值（兼容数据库驱动返回的列名大小写差异） */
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

    static Integer toInt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.intValue();
        }
        return Integer.valueOf(String.valueOf(v));
    }

    static Double toDecimal(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        String s = String.valueOf(v).trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
            return null;
        }
        return new BigDecimal(s).doubleValue();
    }
}
