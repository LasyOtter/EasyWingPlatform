package com.easywing.platform.scm.inventory;

import com.easywing.platform.scm.inventory.service.ReportEngineService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 第 1 项新增 6 张报表的造数验证
 * <p>
 * 只验证「SQL 可执行」不够——空结果集无法暴露列别名与取值键不一致的问题。
 * 这里造真实业务数据，断言报表确实算出了预期行数与数值。
 * <p>
 * 夹具统一 {@code rptx-} 前缀，前后清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class RptExtraDefinitionsE2ETest {

    private static final String P = "rptx-";

    @Autowired
    private ReportEngineService engine;
    @Autowired
    private JdbcTemplate jdbc;

    private String dsId;
    private String skcId;
    private String headId;
    private String lineId;

    /** 主键列多为 char(36)：前缀 5 字符 + 截断后的 31 位 hex，正好 36 */
    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "").substring(0, 31);
    }

    @BeforeEach
    void setUp() {
        clean();
        dsId = uid();
        skcId = uid();
        headId = uid();
        lineId = uid();

        jdbc.update("INSERT INTO DS_Design (Id, DesignCode, DesignSeason, OrganizationId, OrgId) VALUES (?,?,?,?,?)",
                dsId, "D-" + dsId.substring(5, 11), "春", 9, 7);
        jdbc.update("""
                INSERT INTO DS_ItemSkc (Id, ItemSkc, ItemName, ItemSpu, StandardPrice, DsId, IsEnabled)
                VALUES (?,?,?,?,?,?,1)
                """, skcId, "SKC" + skcId.substring(5, 10), "测试品", "SPU-X", 100.00, dsId);
        jdbc.update("""
                INSERT INTO PO_ProductHeader (HeadId, OrderNum, OrderStatus, OrderCategory, AuditStatus,
                                              OrganizationId, OrgId, DsId, CreateDate)
                VALUES (?,?,1,'首单',3,9,7,?, NOW())
                """, headId, "PO" + headId.substring(5, 10), dsId);
        jdbc.update("""
                INSERT INTO PO_ProductLine (LineId, HeadId, ItemSkcId, PoStatus, Qty_Total, PoUnitPrice,
                                            ReqStorageDate, NewReqStorageDate)
                VALUES (?,?,?,'正常',10,50.00, NOW(), NOW())
                """, lineId, headId, skcId);
    }

    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM PDC_MarkupApplyLine WHERE HeadId IN (SELECT HeadId FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE ?)", P + "%");
        jdbc.update("DELETE FROM PDC_MarkupApplyHeader WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_StorageOrderLine WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_StorageOrderHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_CutOrder WHERE PoProductLineId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductLine WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PO_ProductHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_ItemSkc WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM FNC_CostAccountHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM PDC_OrderAllot WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM VD_Vendor WHERE Id LIKE ?", P + "%");
        // 注意：不要清空 BASE_Week —— 它是全局日历基础数据，
        // 由 WeekCalendarService/启动兜底维护，测试不应破坏真实库。
    }

    @Test
    @DisplayName("计划与生产对比：审核通过采购单按订单类别汇总下单量")
    void planAndProduct() {
        Map<String, Object> p = new HashMap<>();
        p.put("dateFrom", "2000-01");
        p.put("dateTo", "2099-12");

        Map<String, Object> r = engine.query("PO_PLAN_AND_PRODUCT", p, 1, 10, null, null);
        List<?> rows = (List<?>) r.get("records");
        assertNotNull(rows);
        assertFalse(rows.isEmpty(), "应至少返回一条下单记录");

        Map<?, ?> row = (Map<?, ?>) rows.stream()
                .filter(o -> "首单".equals(((Map<?, ?>) o).get("orderCategory")))
                .findFirst().orElse(null);
        assertNotNull(row, "应含订单类别=首单的行");
        // 春季 10 件，SKC 1 个
        assertEquals(10, ((Number) row.get("sprQtyTotal")).intValue(), "春季下单量应为 10");
        assertEquals(1, ((Number) row.get("skcCountSum")).intValue(), "SKC 数应为 1");
        assertEquals(1, ((Number) row.get("sprSkcCount")).intValue(), "春 SKC 数应为 1");
    }

    @Test
    @DisplayName("成品入库汇总(按金额)：入库量×采购单价 得到金额与均价")
    void storageOrderSumAmt() {
        String shId = uid();
        jdbc.update("INSERT INTO PDC_StorageOrderHeader (HeadId, OrderNum, StorageCategory, CreateDate) VALUES (?,?,'成品',NOW())",
                shId, "PO" + headId.substring(5, 10));
        jdbc.update("""
                INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId, Qty_Total)
                VALUES (?,?,?,4)
                """, uid(), shId, lineId);

        Map<String, Object> r = engine.query("PDC_STORAGE_ORDER_SUM_AMT", new HashMap<>(), 1, 10, null, null);
        List<?> rows = (List<?>) r.get("records");
        assertFalse(rows.isEmpty(), "应有入库汇总行");
        Map<?, ?> row = (Map<?, ?>) rows.get(0);
        assertEquals(4, ((Number) row.get("qtyTotal")).intValue(), "入库数量应为 4");
        // 4 × 50 = 200；均价 50
        assertEquals(200.0, ((Number) row.get("price")).doubleValue(), 0.01);
        assertEquals(50.0, ((Number) row.get("billCost")).doubleValue(), 0.01);
    }

    @Test
    @DisplayName("在途报表(周)：采购10件、入库4件 → 在途 6")
    void transitWeek() {
        String shId = uid();
        jdbc.update("INSERT INTO PDC_StorageOrderHeader (HeadId, OrderNum, StorageCategory, CreateDate) VALUES (?,?,'成品',NOW())",
                shId, "PO" + headId.substring(5, 10));
        jdbc.update("INSERT INTO PDC_StorageOrderLine (LineId, HeadId, PoProductLineId, Qty_Total) VALUES (?,?,?,4)",
                uid(), shId, lineId);
        // 要求入库日落在当前年；确保 BASE_Week 覆盖该日期（表可能为空或已被其他测试清空）
        int year = java.time.LocalDate.now().getYear();
        Integer weekCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM BASE_Week WHERE WeekYear = ?", Integer.class, year);
        if (weekCount == null || weekCount == 0) {
            // 与 WeekCalendarServiceImpl 同一规则：每月 1 日起周、周日或月末收周
            int weekIndex = 1, dayNum = 1;
            java.time.LocalDate weekBegin = java.time.LocalDate.of(year, 1, 1);
            java.time.LocalDate cursor = weekBegin;
            java.time.LocalDate end = java.time.LocalDate.of(year, 12, 31);
            while (!cursor.isAfter(end)) {
                if (cursor.getDayOfMonth() == 1) {
                    weekIndex = 1;
                    dayNum = 1;
                    weekBegin = cursor;
                }
                if (cursor.getDayOfWeek() == java.time.DayOfWeek.MONDAY) {
                    weekBegin = cursor;
                    dayNum = 1;
                }
                boolean lastDay = cursor.getDayOfMonth()
                        == java.time.YearMonth.from(cursor).lengthOfMonth();
                if (cursor.getDayOfWeek() == java.time.DayOfWeek.SUNDAY || lastDay) {
                    jdbc.update("""
                            INSERT INTO BASE_Week (BeginDate, EndDate, WeekIndex, WeekName, WeekName2,
                                                   WeekMonth, WeekYear, DayNum)
                            VALUES (?,?,?,?,?,?,?,?)
                            """,
                            weekBegin.atStartOfDay(),
                            cursor.atTime(23, 59, 59),
                            weekIndex, "第" + weekIndex + "周",
                            cursor.getMonthValue() + "月第" + weekIndex + "周",
                            weekBegin.getMonthValue(), weekBegin.getYear(), dayNum);
                    weekIndex++;
                    dayNum = 0;
                }
                dayNum++;
                cursor = cursor.plusDays(1);
            }
        }

        Map<String, Object> p = new HashMap<>();
        p.put("invYear", year);
        Map<String, Object> r = engine.query("PDC_TRANSIT_WEEK", p, 1, 50, null, null);
        List<?> rows = (List<?>) r.get("records");
        assertFalse(rows.isEmpty(), "应返回在途行");
        double total = rows.stream()
                .mapToDouble(o -> ((Number) ((Map<?, ?>) o).get("invQty")).doubleValue())
                .sum();
        assertEquals(6.0, total, 0.001, "在途数量应为 采购10 - 入库4 = 6");
    }

    @Test
    @DisplayName("加价申请明细：加价金额 = 差价 × 用量，加价总额再乘采购量")
    void markupDetail() {
        String mhId = uid();
        jdbc.update("INSERT INTO PDC_MarkupApplyHeader (HeadId, PoProductLineId, AuditStatus) VALUES (?,?,3)",
                mhId, lineId);
        jdbc.update("""
                INSERT INTO PDC_MarkupApplyLine (LineId, HeadId, OrderCatagory, OldPrice, NewPrice, UnitQty, MarkupReason)
                VALUES (?,?,'加工费',50,52,1,'加工费')
                """, uid(), mhId);

        Map<String, Object> r = engine.query("PDC_MARKUP_DETAIL", new HashMap<>(), 1, 10, null, null);
        List<?> rows = (List<?>) r.get("records");
        assertFalse(rows.isEmpty(), "应返回加价明细行");
        Map<?, ?> row = (Map<?, ?>) rows.get(0);
        assertEquals(2.0, ((Number) row.get("increaseAmt")).doubleValue(), 0.001, "加价金额=2×1");
        assertEquals(20.0, ((Number) row.get("increaseAmtTotal")).doubleValue(), 0.001, "加价总额=2×1×10");
        assertEquals(4.0, ((Number) row.get("increaseAmtPer")).doubleValue(), 0.01, "加价率=2/50×100");
    }

    @Test
    @DisplayName("加价申请供应商汇总：按供应商×加价归类聚合")
    void markupVdSum() {
        String vdId = uid();
        jdbc.update("INSERT INTO VD_Vendor (Id, VdShortName, VdName, VdCategory, VdType, IsEnabled) VALUES (?,?,?,?,?,1)",
                vdId, "供应商" + vdId.substring(5, 9), "测试供应商", "成衣", "生产商");
        jdbc.update("INSERT INTO PDC_OrderAllot (Id, OrderNum, VdId) VALUES (?,?,?)",
                uid(), "PO" + headId.substring(5, 10), vdId);
        String mhId = uid();
        jdbc.update("INSERT INTO PDC_MarkupApplyHeader (HeadId, PoProductLineId, AuditStatus) VALUES (?,?,3)",
                mhId, lineId);
        jdbc.update("""
                INSERT INTO PDC_MarkupApplyLine (LineId, HeadId, OldPrice, NewPrice, UnitQty, MarkupReason)
                VALUES (?,?,50,53,1,'加工费')
                """, uid(), mhId);

        Map<String, Object> r = engine.query("PDC_MARKUP_VD_SUM", new HashMap<>(), 1, 10, null, null);
        List<?> rows = (List<?>) r.get("records");
        assertFalse(rows.isEmpty(), "应返回供应商汇总行");
        Map<?, ?> row = (Map<?, ?>) rows.get(0);
        assertEquals("加工费", row.get("jjType"));
        assertEquals(1, ((Number) row.get("lineCount")).intValue());
        assertEquals(3.0, ((Number) row.get("jjPriceSum")).doubleValue(), 0.001);
    }

    @Test
    @DisplayName("供应商物料使用查询：无大货BOM时为空，不报错")
    void vdMtrUseEmpty() {
        Map<String, Object> r = engine.query("PO_VD_MTR_USE", new HashMap<>(), 1, 10, null, null);
        assertNotNull(r.get("records"));
        assertEquals(0, ((Number) r.get("total")).intValue(), "无BOM数据应为空");
    }
}
