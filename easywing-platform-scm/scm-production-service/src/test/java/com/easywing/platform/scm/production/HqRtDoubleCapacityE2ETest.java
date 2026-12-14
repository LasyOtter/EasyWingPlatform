package com.easywing.platform.scm.production;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.production.controller.CapacityMonitorController;
import com.easywing.platform.scm.production.controller.DoubleSampleDubVdController;
import com.easywing.platform.scm.production.controller.HqRtController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 货期实时跟进 + 双样衣复版 + 产能实时监控 端到端测试（移植原 PDC 三控制器口径）。
 * <p>夹具 {@code hq-} 前缀（保证 GUID 列 ≤36 位），清理按前缀删除头/行/分配/供应商/开发过程与样衣实例引用。
 */
@SpringBootTest
class HqRtDoubleCapacityE2ETest {

    private static final String P = "hq-";

    @Autowired private HqRtController hqRtController;
    @Autowired private DoubleSampleDubVdController dubController;
    @Autowired private CapacityMonitorController capacityController;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM PLN_ItemPoVd WHERE VdId IN (SELECT Id FROM VD_Vendor WHERE VdShortName LIKE ?)", P + "%");
        jdbc.update("DELETE FROM PDC_OrderAllot WHERE OrderNum LIKE ?", P + "%");
        jdbc.update("DELETE FROM Warn_Developmentprs WHERE Id LIKE ? OR DsId LIKE ?", P + "%", P + "%");
        jdbc.update("DELETE FROM PO_ProductLine WHERE LineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_Vendor WHERE VdShortName LIKE ?", P + "%");
    }

    private Object v(Map<String, Object> row, String key) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey().equalsIgnoreCase(key)) return e.getValue();
        }
        return null;
    }

    private double num(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.doubleValue();
        return Double.parseDouble(o.toString());
    }

    private String vendor(String shortName, double dayAvg, double upRatio) {
        String id = uid();
        jdbc.update("""
                INSERT INTO VD_Vendor (Id, VdShortName, DayCapacityAvg, DayCapacityAvgUpRatio, IsEnabled, CreateDate)
                VALUES (?, ?, ?, ?, 1, NOW())
                """, id, shortName, dayAvg, upRatio);
        return id;
    }

    /** 造头(已审/生产中)+行(正常，含货期与数量)，返回行ID */
    private String productPair(String orderNum, LocalDateTime poCreate,
                               LocalDateTime reqStorage, double qtyTotal, double storageQty) {
        String headId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, AuditStatus, CreateDate, ReqStorageDateMax)
                VALUES (?, ?, 1, 3, ?, ?)
                """, headId, orderNum, poCreate, reqStorage);
        String lineId = uid();
        jdbc.update("""
                INSERT INTO PO_ProductLine (LineId, HeadId, PoStatus, Qty_Total, StorageQty, ReqStorageDate, NewReqStorageDate, CreateDate)
                VALUES (?, ?, '正常', ?, ?, ?, ?, NOW())
                """, lineId, headId, qtyTotal, storageQty, reqStorage, reqStorage);
        return lineId;
    }

    private PageQuery pageQuery() {
        PageQuery q = new PageQuery();
        q.setPage(1);
        q.setSize(20);
        return q;
    }

    @Test
    @DisplayName("货期跟进：未达85%筛选、编辑异常状态机与实时货期历史")
    void hqRtRules() {
        String orderNum = uid();
        LocalDateTime poCreate = LocalDateTime.now().minusDays(20);
        LocalDateTime req = LocalDate.now().plusDays(5).atStartOfDay();
        String lineId = productPair(orderNum, poCreate, req, 100, 50);

        // 未达 85%（入库 50 < 85）应命中，已达筛选不命中
        var under = hqRtController.list(pageQuery(), "1", null, null, null, null, null, null, null, orderNum).getData();
        assertEquals(1, under.getTotal());
        assertEquals(50.0, num(v(under.getRecords().get(0), "poQtyUnCpl")));
        var reached = hqRtController.list(pageQuery(), "0", null, null, null, null, null, null, null, orderNum).getData();
        assertEquals(0, reached.getTotal());

        // 正常 -> 异常：写开始时间；异常 -> 进行中非法；异常 -> 异常完成：累计时长
        var abnormal = new HqRtController.EditRequest("正常销售", "异常", P + "面料未到", "正常",
                req.plusDays(2), P + "跟进");
        hqRtController.edit(lineId, abnormal);
        Map<String, Object> after = jdbc.queryForList(
                "SELECT HqRtScheduleStatus, HqRtExceptionBeginDate FROM PO_ProductLine WHERE LineId = ?", lineId).get(0);
        assertEquals("异常", v(after, "HqRtScheduleStatus"));
        assertNotNull(v(after, "HqRtExceptionBeginDate"));

        var illegal = new HqRtController.EditRequest("正常销售", "进行中", null, "正常", req.plusDays(2), null);
        BizException ex = assertThrows(BizException.class, () -> hqRtController.edit(lineId, illegal));
        assertTrue(ex.getMessage().contains("只能转变为"));

        var done = new HqRtController.EditRequest("正常销售", "异常完成", P + "面料未到", "正常", req.plusDays(3), P + "完成");
        var out = hqRtController.edit(lineId, done).getData();
        assertNotNull(v(out, "hqRtExceptionTimeSpent"));
        String his = (String) v(out, "hqRtReqStorageDateHis");
        assertTrue(his.contains("设置为"));
    }

    @Test
    @DisplayName("双样衣复版：编辑五项、清空不删行、缺行明确报错")
    void doubleSampleRules() {
        String rowId = uid();
        String vd1 = vendor(P + "复版厂一", 100, 10);
        jdbc.update("""
                INSERT INTO Warn_Developmentprs (Id, DsId, CreateDate)
                VALUES (?, ?, NOW())
                """, rowId, uid());

        dubController.edit(rowId, new DoubleSampleDubVdController.EditRequest(
                vd1, null, P + "分配人", LocalDateTime.now(), LocalDateTime.now().plusDays(3)));
        Map<String, Object> row = jdbc.queryForList(
                "SELECT DoubleSampleDubVdId, AllotUser FROM Warn_Developmentprs WHERE Id = ?", rowId).get(0);
        assertEquals(vd1, v(row, "DoubleSampleDubVdId"));
        assertEquals(P + "分配人", v(row, "AllotUser"));

        dubController.clear(rowId);
        Map<String, Object> cleared = jdbc.queryForList(
                "SELECT DoubleSampleDubVdId, AllotUser FROM Warn_Developmentprs WHERE Id = ?", rowId).get(0);
        assertNull(v(cleared, "DoubleSampleDubVdId"));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM Warn_Developmentprs WHERE Id = ?", Integer.class, rowId));

        assertThrows(BizException.class, () -> dubController.clear(uid()));
    }

    @Test
    @DisplayName("产能监控：已分配按日展开、剩余/月剩余与极限产能口径")
    void capacityRules() {
        String shortName = P + "监控厂";
        String vdId = vendor(shortName, 100, 20); // 极限 = 120
        String orderNum = uid();
        LocalDate monthDay = LocalDate.of(2026, 6, 10);
        productPair(orderNum, LocalDateTime.of(2026, 5, 1, 0, 0),
                monthDay.atStartOfDay(), 50, 0);
        jdbc.update("INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId, CreateDate) VALUES (?, ?, ?, NOW())",
                uid(), orderNum, vdId);
        jdbc.update("""
                INSERT INTO PLN_ItemPoVd (Id, VdId, PlanDate, MthCapacityQty, CreateDate)
                VALUES (?, ?, ?, 2000, NOW())
                """, uid(), vdId, java.sql.Date.valueOf(LocalDate.of(2026, 6, 1)));

        var data = capacityController.monitor(
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30), "1", shortName).getData();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("rows");
        // 真实库已迁入大量带产能的供应商，监控会列出当月有产能/分配的工厂；
        // 这里只定位本次造数的那一家，不要求结果集只有 1 行。
        Map<String, Object> row = rows.stream()
                .filter(r -> shortName.equals(v(r, "vdShortName")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("未找到测试供应商 " + shortName + " 的产能行"));
        assertEquals("2026-06", v(row, "month"));
        assertEquals(120, ((Number) v(row, "dayCapacityAvgMax")).intValue());
        assertEquals(70.0, num(v(row, "day10")), 0.001); // 120 - 50
        assertEquals(50.0, num(v(row, "mthCapacityQtyAllot")), 0.001);
        assertEquals(1950.0, num(v(row, "mthCapacityQtyRemain")), 0.001);
    }
}
