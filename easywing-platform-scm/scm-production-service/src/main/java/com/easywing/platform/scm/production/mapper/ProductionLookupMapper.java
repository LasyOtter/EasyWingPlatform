package com.easywing.platform.scm.production.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.easywing.platform.scm.production.entity.CutOrder;
import com.easywing.platform.scm.production.entity.DelayApplyLine;
import com.easywing.platform.scm.production.entity.OrderAllot;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 生产域跨表/单号/监控/跟进查询 Mapper。
 * <p>
 * 承载原直接 SQL 访问的 join、投影、子查询、行锁与动态 SQL；
 * 参数统一绑定（Wrapper 条件值 / MyBatis-Plus {@code {n}} 占位），Map 结果键使用显式别名保持前端契约。
 * <p>
 * 查询类方法均为 default 方法：单表走 MyBatis-Plus Wrapper 或单表查询，跨表 join、聚合、
 * 动态条件、分页在 Java 内存合并；{@code FOR UPDATE} 行锁经 SqlRunner 单表语句执行，非 SELECT 语句保留注解 SQL。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface ProductionLookupMapper {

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

    private static double num(Object v) {
        if (v == null) {
            return 0d;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        return new BigDecimal(String.valueOf(v)).doubleValue();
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

    private static Map<String, Object> rowMap(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int j = 0; j + 1 < kv.length; j += 2) {
            m.put(String.valueOf(kv[j]), kv[j + 1]);
        }
        return m;
    }

    private static <T, R> R m(
            Class<T> entity,
            com.baomidou.mybatisplus.core.toolkit.support.SFunction<
                            com.baomidou.mybatisplus.core.mapper.BaseMapper<T>, R>
                    fn) {
        return SqlHelper.execute(entity, fn);
    }

    private static long countOf(Class<?> entity, QueryWrapper<?> qw) {
        @SuppressWarnings("unchecked")
        QueryWrapper<Object> q = (QueryWrapper<Object>) qw;
        return m((Class<Object>) entity, b -> {
            Long c = b.selectCount(q);
            return c == null ? 0L : c;
        });
    }

    private static long countOf(
            Class<?> entity, com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<?> qw) {
        @SuppressWarnings("unchecked")
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Object> q =
                (com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Object>) qw;
        return m((Class<Object>) entity, b -> {
            Long c = b.selectCount(q);
            return c == null ? 0L : c;
        });
    }

    private static Map<String, Map<String, Object>> byKey(List<Map<String, Object>> rows, String keyCol) {
        Map<String, Map<String, Object>> out = new HashMap<>();
        for (Map<String, Object> r : rows) {
            String k = gs(r, keyCol);
            if (k != null) {
                out.putIfAbsent(k, r);
            }
        }
        return out;
    }

    private static List<Map<String, Object>> inBatches(
            Collection<String> vals,
            int batch,
            java.util.function.Function<List<String>, List<Map<String, Object>>> fn) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (vals == null || vals.isEmpty()) {
            return out;
        }
        List<String> list = new ArrayList<>(vals);
        for (int j = 0; j < list.size(); j += batch) {
            out.addAll(fn.apply(list.subList(j, Math.min(j + batch, list.size()))));
        }
        return out;
    }

    // ==================== 单号生成器（BASE_OrderNum） ====================

    /**
     * 行锁读取最大序号：{@code FOR UPDATE} 无法由 Wrapper 表达，保留受控单表语句（条件值 {0}/{1} 占位转义）。
     * 调用方处于 {@code REQUIRES_NEW} 事务中，行锁在事务提交前有效。
     */
    default List<Map<String, Object>> selectOrderNumForUpdate(
            @Param("catagory") String catagory, @Param("year") int year) {
        return SqlRunner.db()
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

    // ==================== 供应商数据范围（VdScopeResolver） ====================

    /**
     * 读取用户的供应商绑定（{@code scm_vd_id}）。
     * <p>表名来自配置 {@code scm.user.table}（默认 {@code maku_boot.sys_user}），只允许「库.表」标识符，
     * 否则拒绝，防止动态表名注入；用户 Id 以 {0} 占位转义。
     */
    default List<String> selectUserVdId(@Param("tableName") String tableName, @Param("userId") String userId) {
        String table = tableName == null ? "" : tableName.trim();
        if (!table.matches("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)?")) {
            throw new IllegalArgumentException("非法的用户表名: " + tableName);
        }
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList(
                        "SELECT scm_vd_id AS scm_vd_id FROM " + table
                                + " WHERE id = {0} AND (deleted = 0 OR deleted IS NULL)",
                        userId);
        List<String> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            out.add(gs(r, "scm_vd_id"));
        }
        return out;
    }

    // ==================== 订单分配（OrderAllotServiceImpl） ====================

    default List<Integer> selectLatestOrderStatus(@Param("orderNum") String orderNum) {
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList(
                        "SELECT OrderStatus FROM PO_ProductHeader WHERE OrderNum = {0} ORDER BY CreateDate DESC LIMIT 1",
                        orderNum);
        List<Integer> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            out.add(i(g(r, "OrderStatus")));
        }
        return out;
    }

    default Integer selectOrderAllotAuditStatus(@Param("id") String id) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT AuditStatus FROM PDC_OrderAllot WHERE Id = {0}", id);
        return rows.isEmpty() ? null : i(g(rows.get(0), "AuditStatus"));
    }

    default Integer selectOrderStatus(@Param("orderNum") String orderNum) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT OrderStatus FROM PO_ProductHeader WHERE OrderNum = {0}", orderNum);
        return rows.isEmpty() ? null : i(g(rows.get(0), "OrderStatus"));
    }

    // ==================== 跟单（MerchandiserInfoServiceImpl） ====================

    default List<Map<String, Object>> selectPurchaseOrderDate(@Param("lineId") String lineId) {
        List<Map<String, Object>> lines =
                SqlRunner.db().selectList("SELECT HeadId FROM PO_ProductLine WHERE LineId = {0}", lineId);
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> heads = SqlRunner.db()
                .selectList(
                        "SELECT CreateDate AS orderDate, OrderNum AS orderNum FROM PO_ProductHeader WHERE HeadId = {0}",
                        gs(lines.get(0), "HeadId"));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> h : heads) {
            out.add(rowMap("orderDate", g(h, "orderDate"), "orderNum", g(h, "orderNum")));
        }
        return out;
    }

    default List<Map<String, Object>> selectMerchandiserIdsByLine(@Param("lineId") String lineId) {
        return SqlRunner.db().selectList("SELECT Id FROM PDC_MerchandiserInfo WHERE PoProductLineId = {0}", lineId);
    }

    default List<Map<String, Object>> selectPurchaseLineWithHeader(@Param("lineId") String lineId) {
        List<Map<String, Object>> lines =
                SqlRunner.db().selectList("SELECT LineId, HeadId FROM PO_ProductLine WHERE LineId = {0}", lineId);
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Object> pl = lines.get(0);
        String headId = gs(pl, "HeadId");
        List<Map<String, Object>> heads = headId == null
                ? List.of()
                : SqlRunner.db().selectList("SELECT HeadId, OrderNum FROM PO_ProductHeader WHERE HeadId = {0}", headId);
        Map<String, Object> h = heads.isEmpty() ? null : heads.get(0);
        return List.of(rowMap(
                "lineId", g(pl, "LineId"),
                "headId", h == null ? null : g(h, "HeadId"),
                "orderNum", h == null ? null : g(h, "OrderNum")));
    }

    default long countOrderAllotByOrderNum(@Param("orderNum") String orderNum) {
        return countOf(OrderAllot.class, Wrappers.<OrderAllot>lambdaQuery().eq(OrderAllot::getOrderNum, orderNum));
    }

    @Update(
            "UPDATE PDC_OrderAllot SET Merchandiser = #{merchandiser}, ModifyDate = #{modifyDate} WHERE OrderNum = #{orderNum}")
    int updateOrderAllotMerchandiser(
            @Param("merchandiser") String merchandiser,
            @Param("modifyDate") LocalDateTime modifyDate,
            @Param("orderNum") String orderNum);

    // ==================== 延期申请（DelayApplyHeaderServiceImpl） ====================

    default long countAllotByOrderNum(@Param("orderNum") String orderNum) {
        return countOrderAllotByOrderNum(orderNum);
    }

    default List<Map<String, Object>> selectOrderStatusRows(@Param("orderNum") String orderNum) {
        return SqlRunner.db().selectList("SELECT OrderStatus FROM PO_ProductHeader WHERE OrderNum = {0}", orderNum);
    }

    default long countDelayApplyLines(@Param("lineId") String lineId) {
        return countOf(
                DelayApplyLine.class,
                Wrappers.<DelayApplyLine>lambdaQuery().eq(DelayApplyLine::getPoProductLineId, lineId));
    }

    // ==================== 双样衣复版工厂（DoubleSampleDubVdController） ====================

    /** Warn_Developmentprs 基础行（按条件过滤） */
    private static List<Map<String, Object>> devPrsRows(String designCode, String dsId) {
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList(
                        "SELECT Id, DsId, DoubleSampleDubVdId, DoubleSampleDubVdId2, AllotUser, AllotDate, TakeBackDate, "
                                + "EmSubmitDate, DubCompleteDate, IsDoubleSample, CreateDate FROM Warn_Developmentprs");
        if (isBlank(designCode) && isBlank(dsId)) {
            return rows;
        }
        if (!isBlank(dsId)) {
            rows = rows.stream().filter(r -> dsId.equals(gs(r, "DsId"))).toList();
        }
        if (!isBlank(designCode)) {
            Set<String> dsIds = new HashSet<>();
            List<Map<String, Object>> designs =
                    SqlRunner.db().selectList("SELECT Id FROM DS_Design WHERE DesignCode = {0}", designCode);
            for (Map<String, Object> d : designs) {
                dsIds.add(gs(d, "Id"));
            }
            // 原 SQL：LEFT JOIN DS_Design ON ds.Id = wd.DsId WHERE ds.DesignCode = #{designCode}
            // 无匹配设计时 LEFT JOIN 行被过滤，结果为空
            rows = rows.stream().filter(r -> dsIds.contains(gs(r, "DsId"))).toList();
        }
        return rows;
    }

    default long countDoubleSampleDubVds(@Param("designCode") String designCode, @Param("dsId") String dsId) {
        return devPrsRows(designCode, dsId).size();
    }

    default List<Map<String, Object>> selectDoubleSampleDubVds(
            @Param("designCode") String designCode,
            @Param("dsId") String dsId,
            @Param("size") int size,
            @Param("offset") int offset) {
        List<Map<String, Object>> rows = new ArrayList<>(devPrsRows(designCode, dsId));
        rows.sort(Comparator.comparing(
                (Map<String, Object> r) -> dt(g(r, "CreateDate")), Comparator.nullsLast(Comparator.reverseOrder())));
        int from = Math.max(offset, 0);
        if (from >= rows.size()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> page = rows.subList(from, Math.min(rows.size(), from + Math.max(size, 0)));
        Set<String> dsIds =
                page.stream().map(r -> gs(r, "DsId")).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, Map<String, Object>> designs = new HashMap<>();
        if (!dsIds.isEmpty()) {
            for (Map<String, Object> d : inBatches(dsIds, 500, chunk -> SqlRunner.db()
                    .selectList(
                            "SELECT Id, DesignCode, DesignYear, DesignSeason, Band FROM DS_Design WHERE Id IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray()))) {
                designs.putIfAbsent(gs(d, "Id"), d);
            }
        }
        Set<String> vdIds = new HashSet<>();
        for (Map<String, Object> r : page) {
            if (g(r, "DoubleSampleDubVdId") != null) {
                vdIds.add(gs(r, "DoubleSampleDubVdId"));
            }
            if (g(r, "DoubleSampleDubVdId2") != null) {
                vdIds.add(gs(r, "DoubleSampleDubVdId2"));
            }
        }
        Map<String, Map<String, Object>> vendors = new HashMap<>();
        if (!vdIds.isEmpty()) {
            for (Map<String, Object> v : inBatches(vdIds, 500, chunk -> SqlRunner.db()
                    .selectList(
                            "SELECT Id, VdShortName FROM VD_Vendor WHERE Id IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray()))) {
                vendors.putIfAbsent(gs(v, "Id"), v);
            }
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : page) {
            Map<String, Object> ds = designs.get(gs(r, "DsId"));
            Map<String, Object> v1 = vendors.get(gs(r, "DoubleSampleDubVdId"));
            Map<String, Object> v2 = vendors.get(gs(r, "DoubleSampleDubVdId2"));
            out.add(rowMap(
                    "id", g(r, "Id"),
                    "dsId", g(r, "DsId"),
                    "designCode", ds == null ? null : g(ds, "DesignCode"),
                    "designYear", ds == null ? null : g(ds, "DesignYear"),
                    "designSeason", ds == null ? null : g(ds, "DesignSeason"),
                    "band", ds == null ? null : g(ds, "Band"),
                    "doubleSampleDubVdId", g(r, "DoubleSampleDubVdId"),
                    "doubleSampleDubVdId2", g(r, "DoubleSampleDubVdId2"),
                    "vdShortName", v1 == null ? null : g(v1, "VdShortName"),
                    "vdShortName2", v2 == null ? null : g(v2, "VdShortName"),
                    "allotUser", g(r, "AllotUser"),
                    "allotDate", g(r, "AllotDate"),
                    "takeBackDate", g(r, "TakeBackDate"),
                    "emSubmitDate", g(r, "EmSubmitDate"),
                    "dubCompleteDate", g(r, "DubCompleteDate"),
                    "isDoubleSample", g(r, "IsDoubleSample"),
                    "createDate", g(r, "CreateDate")));
        }
        return out;
    }

    default long countDevelopmentprsById(@Param("id") String id) {
        return SqlRunner.db().selectCount("SELECT COUNT(*) FROM Warn_Developmentprs WHERE Id = {0}", id);
    }

    @Update(
            """
            UPDATE Warn_Developmentprs
               SET DoubleSampleDubVdId = #{vd1}, DoubleSampleDubVdId2 = #{vd2}, AllotUser = #{allotUser},
                   AllotDate = #{allotDate}, TakeBackDate = #{takeBackDate}
             WHERE Id = #{id}
            """)
    int updateDoubleSampleDubVd(
            @Param("vd1") String vd1,
            @Param("vd2") String vd2,
            @Param("allotUser") String allotUser,
            @Param("allotDate") LocalDateTime allotDate,
            @Param("takeBackDate") LocalDateTime takeBackDate,
            @Param("id") String id);

    @Update(
            """
            UPDATE Warn_Developmentprs
               SET DoubleSampleDubVdId = NULL, DoubleSampleDubVdId2 = NULL,
                   AllotUser = NULL, AllotDate = NULL, TakeBackDate = NULL
             WHERE Id = #{id}
            """)
    int clearDoubleSampleDubVd(@Param("id") String id);

    // ==================== 货期实时跟进（HqRtController） ====================

    /** 货期跟进筛选结果（按行内存筛选），返回制单行 → 抬头 合并后的行列表 */
    private static List<Map<String, Object>> hqRtFiltered(
            String ud85,
            LocalDateTime reqStorageDateFrom,
            LocalDateTime reqStorageDateTo,
            LocalDateTime poCreateDateFrom,
            LocalDateTime poCreateDateTo,
            String hqRtScheduleStatus,
            String hqRtSampleScheduleStatus,
            String vdShortName,
            String orderNum) {
        List<Map<String, Object>> lines = SqlRunner.db()
                .selectList(
                        "SELECT LineId, HeadId, PoStatus, StorageQty, Qty_Total, ItemSkcId, ReqStorageDate, NewReqStorageDate, "
                                + "HqRtReqStorageDate, HqRtReqStorageDateHis, HqRtModifyDate, HqRtModifyBy, HqRtRemark, "
                                + "HqRtScheduleStatus, HqRtExceptionReason, HqRtExceptionBeginDate, HqRtExceptionCompleteDate, "
                                + "HqRtExceptionTimeSpent, HqRtSampleScheduleStatus, HqRtSampleExceptionBeginDate, "
                                + "HqRtSampleExceptionCompleteDate, HqRtSampleExceptionTimeSpent, HqRtOutCheckResultDesc, "
                                + "HqRtOutCheckResultLastDate, StorageOntimeDate, StorageQty AS StorageQty2 FROM PO_ProductLine");
        if (lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> headIds = lines.stream()
                .map(l -> gs(l, "HeadId"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, Map<String, Object>> headers = new HashMap<>();
        for (Map<String, Object> h : inBatches(headIds, 500, chunk -> SqlRunner.db()
                .selectList(
                        "SELECT HeadId, OrderNum, OrderStatus, OrderCategory, SaleCatagory, ProcessCategory, Merchandiser, "
                                + "CreateDate, ReqStorageDateMax, NewReqStorageDateMax, HqRtReqStorageDateMax "
                                + "FROM PO_ProductHeader WHERE HeadId IN (" + inMarks(chunk.size()) + ")",
                        chunk.toArray()))) {
            headers.putIfAbsent(gs(h, "HeadId"), h);
        }
        // vdShortName → 制单号集合（EXISTS PDC_OrderAllot oa JOIN VD_Vendor vd ON vd.Id = oa.VdId WHERE vd.VdShortName = ?
        // AND oa.OrderNum = ph.OrderNum）
        Set<String> vdOrderNums = null;
        if (!isBlank(vdShortName)) {
            Set<String> vdIds = new HashSet<>();
            for (Map<String, Object> v :
                    SqlRunner.db().selectList("SELECT Id FROM VD_Vendor WHERE VdShortName = {0}", vdShortName)) {
                vdIds.add(gs(v, "Id"));
            }
            vdOrderNums = new HashSet<>();
            if (!vdIds.isEmpty()) {
                for (Map<String, Object> oa : inBatches(vdIds, 500, chunk -> SqlRunner.db()
                        .selectList(
                                "SELECT OrderNum FROM PDC_OrderAllot WHERE VdId IN (" + inMarks(chunk.size()) + ")",
                                chunk.toArray()))) {
                    if (g(oa, "OrderNum") != null) {
                        vdOrderNums.add(gs(oa, "OrderNum"));
                    }
                }
            }
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> pl : lines) {
            Map<String, Object> ph = headers.get(gs(pl, "HeadId"));
            if (ph == null) {
                continue;
            }
            double storageQty = num(g(pl, "StorageQty"));
            double qtyTotal = num(g(pl, "Qty_Total"));
            if ("1".equals(ud85)) {
                if (!(storageQty < qtyTotal * 0.85)) {
                    continue;
                }
            } else if ("0".equals(ud85)) {
                if (!(storageQty >= qtyTotal * 0.85)) {
                    continue;
                }
            }
            LocalDateTime reqMax = dt(g(ph, "ReqStorageDateMax"));
            if (reqStorageDateFrom != null && (reqMax == null || reqMax.isBefore(reqStorageDateFrom))) {
                continue;
            }
            if (reqStorageDateTo != null && (reqMax == null || !reqMax.isBefore(reqStorageDateTo))) {
                continue;
            }
            LocalDateTime createDate = dt(g(ph, "CreateDate"));
            if (poCreateDateFrom != null && (createDate == null || createDate.isBefore(poCreateDateFrom))) {
                continue;
            }
            if (poCreateDateTo != null && (createDate == null || !createDate.isBefore(poCreateDateTo))) {
                continue;
            }
            if (!isBlank(hqRtScheduleStatus) && !hqRtScheduleStatus.equals(g(pl, "HqRtScheduleStatus"))) {
                continue;
            }
            if (!isBlank(hqRtSampleScheduleStatus)
                    && !hqRtSampleScheduleStatus.equals(g(pl, "HqRtSampleScheduleStatus"))) {
                continue;
            }
            if (!isBlank(orderNum) && !orderNum.equals(gs(ph, "OrderNum"))) {
                continue;
            }
            if (vdOrderNums != null && !vdOrderNums.contains(gs(ph, "OrderNum"))) {
                continue;
            }
            Map<String, Object> merged = new LinkedHashMap<>();
            merged.put("pl", pl);
            merged.put("ph", ph);
            out.add(merged);
        }
        return out;
    }

    default long countHqRtRows(
            @Param("ud85") String ud85,
            @Param("reqStorageDateFrom") LocalDateTime reqStorageDateFrom,
            @Param("reqStorageDateTo") LocalDateTime reqStorageDateTo,
            @Param("poCreateDateFrom") LocalDateTime poCreateDateFrom,
            @Param("poCreateDateTo") LocalDateTime poCreateDateTo,
            @Param("hqRtScheduleStatus") String hqRtScheduleStatus,
            @Param("hqRtSampleScheduleStatus") String hqRtSampleScheduleStatus,
            @Param("vdShortName") String vdShortName,
            @Param("orderNum") String orderNum) {
        return hqRtFiltered(
                        ud85,
                        reqStorageDateFrom,
                        reqStorageDateTo,
                        poCreateDateFrom,
                        poCreateDateTo,
                        hqRtScheduleStatus,
                        hqRtSampleScheduleStatus,
                        vdShortName,
                        orderNum)
                .size();
    }

    @SuppressWarnings("unchecked")
    default List<Map<String, Object>> selectHqRtRows(
            @Param("ud85") String ud85,
            @Param("reqStorageDateFrom") LocalDateTime reqStorageDateFrom,
            @Param("reqStorageDateTo") LocalDateTime reqStorageDateTo,
            @Param("poCreateDateFrom") LocalDateTime poCreateDateFrom,
            @Param("poCreateDateTo") LocalDateTime poCreateDateTo,
            @Param("hqRtScheduleStatus") String hqRtScheduleStatus,
            @Param("hqRtSampleScheduleStatus") String hqRtSampleScheduleStatus,
            @Param("vdShortName") String vdShortName,
            @Param("orderNum") String orderNum,
            @Param("size") int size,
            @Param("offset") int offset) {
        List<Map<String, Object>> rows = new ArrayList<>(hqRtFiltered(
                ud85,
                reqStorageDateFrom,
                reqStorageDateTo,
                poCreateDateFrom,
                poCreateDateTo,
                hqRtScheduleStatus,
                hqRtSampleScheduleStatus,
                vdShortName,
                orderNum));
        // ORDER BY COALESCE(HqRtReqStorageDate, NewReqStorageDate, ReqStorageDate) DESC
        rows.sort(Comparator.comparing(
                (Map<String, Object> r) -> {
                    Map<String, Object> pl = (Map<String, Object>) r.get("pl");
                    Object d = g(pl, "HqRtReqStorageDate");
                    if (d == null) {
                        d = g(pl, "NewReqStorageDate");
                    }
                    if (d == null) {
                        d = g(pl, "ReqStorageDate");
                    }
                    return dt(d);
                },
                Comparator.nullsLast(Comparator.reverseOrder())));
        int from = Math.max(offset, 0);
        if (from >= rows.size()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> page = rows.subList(from, Math.min(rows.size(), from + Math.max(size, 0)));
        if (page.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> skcIds = new HashSet<>();
        Set<String> lineIds = new HashSet<>();
        for (Map<String, Object> r : page) {
            Map<String, Object> pl = (Map<String, Object>) r.get("pl");
            if (g(pl, "ItemSkcId") != null) {
                skcIds.add(gs(pl, "ItemSkcId"));
            }
            lineIds.add(gs(pl, "LineId"));
        }
        Map<String, Map<String, Object>> skcs = new HashMap<>();
        if (!skcIds.isEmpty()) {
            for (Map<String, Object> sk : inBatches(skcIds, 500, chunk -> SqlRunner.db()
                    .selectList(
                            "SELECT Id, ItemSkc, ItemSpu, ItemName FROM DS_ItemSkc WHERE Id IN ("
                                    + inMarks(chunk.size()) + ")",
                            chunk.toArray()))) {
                skcs.putIfAbsent(gs(sk, "Id"), sk);
            }
        }
        // cutQty：PDC_CutOrder 按 PoProductLineId 汇总 Qty_Total
        Map<String, Double> cutQty = new HashMap<>();
        Map<String, List<Map<String, Object>>> cutByLine = new HashMap<>();
        for (CutOrder co : m(
                CutOrder.class,
                b -> b.selectList(Wrappers.<CutOrder>lambdaQuery().in(CutOrder::getPoProductLineId, lineIds)))) {
            cutQty.merge(co.getPoProductLineId(), co.getQtyTotal() == null ? 0d : co.getQtyTotal(), Double::sum);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : page) {
            Map<String, Object> pl = (Map<String, Object>) r.get("pl");
            Map<String, Object> ph = (Map<String, Object>) r.get("ph");
            Map<String, Object> sk = skcs.get(gs(pl, "ItemSkcId"));
            boolean hasCut = cutQty.containsKey(gs(pl, "LineId"));
            Double cq = cutQty.get(gs(pl, "LineId"));
            out.add(rowMap(
                    "poLineId", g(pl, "LineId"),
                    "headId", g(pl, "HeadId"),
                    "orderNum", g(ph, "OrderNum"),
                    "orderStatus", g(ph, "OrderStatus"),
                    "orderCategory", g(ph, "OrderCategory"),
                    "saleCatagory", g(ph, "SaleCatagory"),
                    "processCatagory", g(ph, "ProcessCategory"),
                    "merchandiser", g(ph, "Merchandiser"),
                    "poCreateDate", g(ph, "CreateDate"),
                    "reqStorageDateMax", g(ph, "ReqStorageDateMax"),
                    "newReqStorageDateMax", g(ph, "NewReqStorageDateMax"),
                    "hqRtReqStorageDateMax", g(ph, "HqRtReqStorageDateMax"),
                    "itemSkc", sk == null ? null : g(sk, "ItemSkc"),
                    "itemSpu", sk == null ? null : g(sk, "ItemSpu"),
                    "itemName", sk == null ? null : g(sk, "ItemName"),
                    "reqStorageDate", g(pl, "ReqStorageDate"),
                    "newReqStorageDate", g(pl, "NewReqStorageDate"),
                    "hqRtReqStorageDate", g(pl, "HqRtReqStorageDate"),
                    "hqRtReqStorageDateHis", g(pl, "HqRtReqStorageDateHis"),
                    "hqRtModifyDate", g(pl, "HqRtModifyDate"),
                    "hqRtModifyBy", g(pl, "HqRtModifyBy"),
                    "hqRtRemark", g(pl, "HqRtRemark"),
                    "hqRtScheduleStatus", g(pl, "HqRtScheduleStatus"),
                    "hqRtExceptionReason", g(pl, "HqRtExceptionReason"),
                    "hqRtExceptionBeginDate", g(pl, "HqRtExceptionBeginDate"),
                    "hqRtExceptionCompleteDate", g(pl, "HqRtExceptionCompleteDate"),
                    "hqRtExceptionTimeSpent", g(pl, "HqRtExceptionTimeSpent"),
                    "hqRtSampleScheduleStatus", g(pl, "HqRtSampleScheduleStatus"),
                    "hqRtSampleExceptionBeginDate", g(pl, "HqRtSampleExceptionBeginDate"),
                    "hqRtSampleExceptionCompleteDate", g(pl, "HqRtSampleExceptionCompleteDate"),
                    "hqRtSampleExceptionTimeSpent", g(pl, "HqRtSampleExceptionTimeSpent"),
                    "hqRtOutCheckResultDesc", g(pl, "HqRtOutCheckResultDesc"),
                    "hqRtOutCheckResultLastDate", g(pl, "HqRtOutCheckResultLastDate"),
                    "poStatus", g(pl, "PoStatus"),
                    "storageQty", g(pl, "StorageQty"),
                    "poQty", g(pl, "Qty_Total"),
                    "cutQty", hasCut ? cq : null));
        }
        return out;
    }

    default List<Map<String, Object>> selectHqRtVendorShortName(@Param("orderNum") String orderNum) {
        List<Map<String, Object>> allocs =
                SqlRunner.db().selectList("SELECT VdId FROM PDC_OrderAllot WHERE OrderNum = {0}", orderNum);
        Set<String> vdIds = new HashSet<>();
        for (Map<String, Object> a : allocs) {
            if (g(a, "VdId") != null) {
                vdIds.add(gs(a, "VdId"));
            }
        }
        if (vdIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> names = new ArrayList<>();
        for (Map<String, Object> v : SqlRunner.db()
                .selectList(
                        "SELECT VdShortName FROM VD_Vendor WHERE Id IN (" + inMarks(vdIds.size()) + ")",
                        vdIds.toArray())) {
            names.add(gs(v, "VdShortName"));
        }
        names.sort(Comparator.nullsLast(String::compareTo));
        if (names.isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(rowMap("vdShortName", names.get(0)));
    }

    default List<Map<String, Object>> selectHqRtLineById(@Param("lineId") String lineId) {
        return SqlRunner.db()
                .selectList(
                        "SELECT LineId, HeadId, HqRtScheduleStatus, HqRtSampleScheduleStatus, HqRtReqStorageDate, "
                                + "HqRtReqStorageDateHis, HqRtExceptionBeginDate, HqRtExceptionTimeSpent, "
                                + "HqRtSampleExceptionBeginDate, HqRtSampleExceptionTimeSpent, HqRtExceptionCompleteDate, "
                                + "HqRtSampleExceptionCompleteDate FROM PO_ProductLine WHERE LineId = {0}",
                        lineId);
    }

    default LocalDateTime selectPoHeaderCreateDate(@Param("headId") String headId) {
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT CreateDate FROM PO_ProductHeader WHERE HeadId = {0}", headId);
        return rows.isEmpty() ? null : dt(g(rows.get(0), "CreateDate"));
    }

    @Update(
            """
            UPDATE PO_ProductLine SET
                   HqRtScheduleStatus = #{hqRtScheduleStatus}, HqRtExceptionReason = #{hqRtExceptionReason},
                   HqRtSampleScheduleStatus = #{hqRtSampleScheduleStatus},
                   HqRtReqStorageDate = #{hqRtReqStorageDate}, HqRtRemark = #{hqRtRemark},
                   HqRtReqStorageDateHis = #{newHistory}, HqRtExceptionBeginDate = #{newBegin},
                   HqRtExceptionCompleteDate = COALESCE(#{newComplete}, HqRtExceptionCompleteDate),
                   HqRtExceptionTimeSpent = #{spent},
                   HqRtSampleExceptionBeginDate = #{newSampleBegin},
                   HqRtSampleExceptionCompleteDate = COALESCE(#{newSampleComplete}, HqRtSampleExceptionCompleteDate),
                   HqRtSampleExceptionTimeSpent = #{sampleSpent},
                   HqRtModifyDate = #{hqRtModifyDate}, HqRtModifyBy = #{hqRtModifyBy}
             WHERE LineId = #{lineId}
            """)
    int updateHqRtLine(
            @Param("hqRtScheduleStatus") String hqRtScheduleStatus,
            @Param("hqRtExceptionReason") String hqRtExceptionReason,
            @Param("hqRtSampleScheduleStatus") String hqRtSampleScheduleStatus,
            @Param("hqRtReqStorageDate") LocalDateTime hqRtReqStorageDate,
            @Param("hqRtRemark") String hqRtRemark,
            @Param("newHistory") String newHistory,
            @Param("newBegin") LocalDateTime newBegin,
            @Param("newComplete") LocalDateTime newComplete,
            @Param("spent") Double spent,
            @Param("newSampleBegin") LocalDateTime newSampleBegin,
            @Param("newSampleComplete") LocalDateTime newSampleComplete,
            @Param("sampleSpent") Double sampleSpent,
            @Param("hqRtModifyDate") LocalDateTime hqRtModifyDate,
            @Param("hqRtModifyBy") String hqRtModifyBy,
            @Param("lineId") String lineId);

    @Update("UPDATE PO_ProductHeader SET SaleCatagory = #{saleCatagory} WHERE HeadId = #{headId}")
    int updatePoHeaderSaleCatagory(@Param("saleCatagory") String saleCatagory, @Param("headId") String headId);

    // ==================== 产能实时监控（CapacityMonitorController） ====================

    default List<Map<String, Object>> selectCapacityDayAllocated(
            @Param("begin") LocalDateTime begin,
            @Param("end") LocalDateTime end,
            @Param("vdShortName") String vdShortName) {
        // PDC_OrderAllot（VdId）JOIN PO_ProductHeader（OrderNum, AuditStatus=3, OrderStatus IN (1,2)）
        // JOIN PO_ProductLine（HeadId, PoStatus='正常', COALESCE(NewReqStorageDate,ReqStorageDate) ∈ [begin,end)）
        List<Map<String, Object>> headers = SqlRunner.db()
                .selectList(
                        "SELECT HeadId, OrderNum FROM PO_ProductHeader WHERE AuditStatus = 3 AND OrderStatus IN (1, 2)");
        if (headers.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> headIds = new HashSet<>();
        Map<String, String> headToOrder = new HashMap<>();
        for (Map<String, Object> h : headers) {
            headIds.add(gs(h, "HeadId"));
            headToOrder.putIfAbsent(gs(h, "HeadId"), gs(h, "OrderNum"));
        }
        Set<String> vdIds = null;
        if (!isBlank(vdShortName)) {
            vdIds = new HashSet<>();
            for (Map<String, Object> v :
                    SqlRunner.db().selectList("SELECT Id FROM VD_Vendor WHERE VdShortName = {0}", vdShortName)) {
                vdIds.add(gs(v, "Id"));
            }
            if (vdIds.isEmpty()) {
                return new ArrayList<>();
            }
        }
        Set<String> orderNums = new HashSet<>();
        Map<String, Set<String>> orderToVdIds = new HashMap<>();
        for (Map<String, Object> oa : SqlRunner.db().selectList("SELECT OrderNum, VdId FROM PDC_OrderAllot")) {
            if (gs(oa, "OrderNum") == null || gs(oa, "VdId") == null) {
                continue;
            }
            if (vdIds != null && !vdIds.contains(gs(oa, "VdId"))) {
                continue;
            }
            orderNums.add(gs(oa, "OrderNum"));
            orderToVdIds
                    .computeIfAbsent(gs(oa, "OrderNum"), k -> new HashSet<>())
                    .add(gs(oa, "VdId"));
        }
        Set<String> matchedHeadIds = new HashSet<>();
        for (Map.Entry<String, String> e : headToOrder.entrySet()) {
            if (orderNums.contains(e.getValue())) {
                matchedHeadIds.add(e.getKey());
            }
        }
        if (matchedHeadIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> lines = new ArrayList<>();
        for (List<String> chunk : chunks(matchedHeadIds, 500)) {
            lines.addAll(SqlRunner.db()
                    .selectList(
                            "SELECT HeadId, Qty_Total, NewReqStorageDate, ReqStorageDate FROM PO_ProductLine "
                                    + "WHERE PoStatus = '正常' AND HeadId IN (" + inMarks(chunk.size()) + ")",
                            chunk.toArray()));
        }
        // GROUP BY oa.VdId, DATE(COALESCE(NewReqStorageDate, ReqStorageDate)) ; SUM(IFNULL(Qty_Total,0))
        // ORDER 保持 TreeMap 语义：vdId 升序 + reqDate 升序
        Map<String, Map<String, Double>> agg = new java.util.TreeMap<>();
        for (Map<String, Object> pl : lines) {
            Object d = g(pl, "NewReqStorageDate") != null ? g(pl, "NewReqStorageDate") : g(pl, "ReqStorageDate");
            LocalDateTime dts = dt(d);
            if (dts == null || dts.isBefore(begin) || !dts.isBefore(end)) {
                continue;
            }
            String reqDate = dts.toLocalDate().toString();
            String orderNum = headToOrder.get(gs(pl, "HeadId"));
            Set<String> vds = orderToVdIds.getOrDefault(orderNum, Set.of());
            double qty = num(g(pl, "Qty_Total"));
            for (String vdId : vds) {
                agg.computeIfAbsent(vdId, k -> new java.util.TreeMap<>()).merge(reqDate, qty, Double::sum);
            }
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, Map<String, Double>> ve : agg.entrySet()) {
            for (Map.Entry<String, Double> de : ve.getValue().entrySet()) {
                out.add(rowMap("vdId", ve.getKey(), "reqDate", de.getKey(), "poQty", de.getValue()));
            }
        }
        return out;
    }

    default List<Map<String, Object>> selectCapacityMonthPlans(
            @Param("begin") LocalDateTime begin,
            @Param("end") LocalDateTime end,
            @Param("vdShortName") String vdShortName) {
        List<Map<String, Object>> out = new ArrayList<>();
        Set<String> vdIds = null;
        if (!isBlank(vdShortName)) {
            vdIds = new HashSet<>();
            for (Map<String, Object> v :
                    SqlRunner.db().selectList("SELECT Id FROM VD_Vendor WHERE VdShortName = {0}", vdShortName)) {
                vdIds.add(gs(v, "Id"));
            }
            if (vdIds.isEmpty()) {
                return out;
            }
        }
        List<Map<String, Object>> rows =
                SqlRunner.db().selectList("SELECT VdId, PlanDate, MthCapacityQty FROM PLN_ItemPoVd");
        for (Map<String, Object> r : rows) {
            LocalDateTime planDate = dt(g(r, "PlanDate"));
            if (planDate == null || planDate.isBefore(begin) || !planDate.isBefore(end)) {
                continue;
            }
            if (vdIds != null && !vdIds.contains(gs(r, "VdId"))) {
                continue;
            }
            out.add(rowMap(
                    "vdId", g(r, "VdId"), "planDate", g(r, "PlanDate"), "mthCapacityQty", g(r, "MthCapacityQty")));
        }
        return out;
    }

    default List<Map<String, Object>> selectCapacityVendors() {
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList("SELECT Id AS vdId, VdShortName AS vdShortName, DayCapacityAvg AS dayCapacityAvg, "
                        + "DayCapacityAvgUpRatio AS dayCapacityAvgUpRatio FROM VD_Vendor");
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            if (!(num(g(r, "dayCapacityAvg")) > 0)) {
                continue;
            }
            String shortName = gs(r, "vdShortName");
            if ("计划单".equals(shortName)) {
                continue;
            }
            out.add(r);
        }
        return out;
    }

    default List<Map<String, Object>> selectCapacityVendorById(@Param("id") String id) {
        List<Map<String, Object>> rows = SqlRunner.db()
                .selectList(
                        "SELECT VdShortName AS vdShortName, DayCapacityAvg AS dayCapacityAvg, "
                                + "DayCapacityAvgUpRatio AS dayCapacityAvgUpRatio FROM VD_Vendor WHERE Id = {0}",
                        id);
        return rows;
    }

    // ---------- 小工具 ----------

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

    private static <T> List<List<T>> chunks(Collection<T> vals, int batch) {
        List<List<T>> out = new ArrayList<>();
        List<T> list = new ArrayList<>(vals);
        for (int j = 0; j < list.size(); j += batch) {
            out.add(list.subList(j, Math.min(j + batch, list.size())));
        }
        return out;
    }
}
