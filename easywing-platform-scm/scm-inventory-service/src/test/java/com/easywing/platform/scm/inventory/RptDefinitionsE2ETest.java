package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.scm.inventory.service.ReportEngineService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 报表定义种子 可执行性 端到端测试
 * <p>
 * 这是最容易漏掉的一环：报表定义是纯数据（存库的 SQL 字符串），
 * 编译期完全无法发现问题。本测试把每个已注册报表**真实执行一遍**，
 * 确保 SQL 语法、列名、JOIN、参数占位都正确。
 * <p>
 * 依赖 {@code src/main/resources/db/rpt-definitions.sql} 已导入。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class RptDefinitionsE2ETest {

    private static final List<String> REGISTERED = List.of(
            "PDC_DELAY",
            "PO_ITEM_SKU",
            "DS_ITEM_DATA",
            "MTR_INV",
            "PDC_STORAGE_ORDER",
            "PDC_STORAGE_ORDER_SUM",
            "FNC_ACCOUNT_DETAIL",
            "PO_PROGRESS",
            "VD_MTR_CROSS",
            "PDC_CAPACITY_MONITOR",
            "FNC_PAY_UN_IN_AMT",
            "FNC_PAY_UN_IN_DETAIL",
            "FNC_ACCOUNT_PUR",
            "FNC_PREPAY_DETAIL",
            "PO_RPT_PRODUCT",
            "PO_ITEM_MTR_CYCLE",
            "PO_MTR_DEV_DATA",
            "PO_ITEM_MTR_REVIEW",
            "CST_NO_MTR_PRICE",
            "WARN_PRODUCTION",
            "WARN_DESIGN_DEV_DETAIL",
            "WARN_DESIGN_DEV_SUMMARY",
            "WARN_CAPACITY_MATCH",
            "MTR_INV_TRANSACTION",
            "VD_PDC_SCH",
            "VD_STORAGE_ORDER",
            "VD_PDC_RTQ",
            "VD_STORAGE_RETURN",
            "VD_FOB_ORDER",
            "PDC_TRANSIT_SKC",
            "PDC_STORAGE_BY_VENDOR_MONTH",
            "PDC_DELAY_PER",
            "PDC_CYCLE",
            "PDC_PO_ITEM_DETAIL",
            "PDC_PO_ITEM_PROCESS",
            "PDC_PREPARE",
            "PDC_ORDER_ALLOT",
            "PDC_KPI_UNNORMAL",
            "PDC_STORAGE_MONTH",
            "CST_DEV_BOM_COST",
            "CST_ITEM_BOM_COST",
            "CST_ITEM_BOM_COST_NEW",
            "CST_MTR_PRICE_VARIANCE",
            "PDC_STORAGE_ORDER_SUM_AMT",
            "PO_PLAN_AND_PRODUCT",
            "PDC_MARKUP_DETAIL",
            "PDC_MARKUP_VD_SUM",
            "PDC_TRANSIT_WEEK",
            "PO_VD_MTR_USE",
            "DS_DEV_BOM_LIST",
            "DS_BOM_LIST",
            "DS_BOM_TY_LIST",
            "DS_ITEM_BOM_LIST",
            "DS_DEV_SCH",
            "DS_SEC_PROCESS",
            "PO_MTR_APPLY",
            "PO_MTR_BOM_SUM",
            "PO_MTR_BOM_SUM_NEW",
            "ITEM_CYCLE",
            "PO_PRODUCT_MTR_INFO",
            "PDC_DELAY_PER_FACTORY",
            "PDC_DELAY_PER_QUARTER",
            "PDC_TRANSIT_DAY",
            "PDC_TRANSIT_FACTORY",
            "PDC_TRANSIT_STYLE",
            "PDC_TRANSIT_SEASON",
            "PDC_TRANSIT_PO_SKC",
            "PDC_STORAGE_SEASON",
            "PO_PRODUCT_SEASON",
            "PO_PLN_LIMIT_STYLE",
            "PDC_RQT_INTERNAL",
            "PDC_STORAGE_RETURN_INTERNAL",
            "PDC_SCH",
            "PDC_SCH_NEW",
            "PDC_STORAGE_DAY",
            "PDC_STORAGE_WEEK",
            "VD_PLAN_ACTUAL",
            "VD_STORAGE_ORDER_SUM",
            "VD_STORAGE_ORDER_SUM_AMT");

    @Autowired
    private ReportEngineService engine;

    @ParameterizedTest(name = "报表 {0} 查询可执行")
    @ValueSource(
            strings = {
                "PDC_DELAY",
                "PO_ITEM_SKU",
                "DS_ITEM_DATA",
                "MTR_INV",
                "PDC_STORAGE_ORDER",
                "PDC_STORAGE_ORDER_SUM",
                "FNC_ACCOUNT_DETAIL",
                "PO_PROGRESS",
                "VD_MTR_CROSS",
                "PDC_CAPACITY_MONITOR",
                "FNC_PAY_UN_IN_AMT",
                "FNC_PAY_UN_IN_DETAIL",
                "FNC_ACCOUNT_PUR",
                "FNC_PREPAY_DETAIL",
                "PO_RPT_PRODUCT",
                "PO_ITEM_MTR_CYCLE",
                "PO_MTR_DEV_DATA",
                "PO_ITEM_MTR_REVIEW",
                "CST_NO_MTR_PRICE",
                "WARN_PRODUCTION",
                "WARN_DESIGN_DEV_DETAIL",
                "WARN_DESIGN_DEV_SUMMARY",
                "WARN_CAPACITY_MATCH",
                "MTR_INV_TRANSACTION",
                "VD_PDC_SCH",
                "VD_STORAGE_ORDER",
                "VD_PDC_RTQ",
                "VD_STORAGE_RETURN",
                "VD_FOB_ORDER",
                "PDC_TRANSIT_SKC",
                "PDC_STORAGE_BY_VENDOR_MONTH",
                "PDC_DELAY_PER",
                "PDC_CYCLE",
                "PDC_PO_ITEM_DETAIL",
                "PDC_PO_ITEM_PROCESS",
                "PDC_PREPARE",
                "PDC_ORDER_ALLOT",
                "PDC_KPI_UNNORMAL",
                "PDC_STORAGE_MONTH",
                "CST_DEV_BOM_COST",
                "CST_ITEM_BOM_COST",
                "CST_ITEM_BOM_COST_NEW",
                "CST_MTR_PRICE_VARIANCE",
                "PDC_STORAGE_ORDER_SUM_AMT",
                "PO_PLAN_AND_PRODUCT",
                "PDC_MARKUP_DETAIL",
                "PDC_MARKUP_VD_SUM",
                "PDC_TRANSIT_WEEK",
                "PO_VD_MTR_USE",
                "DS_DEV_BOM_LIST",
                "DS_BOM_LIST",
                "DS_BOM_TY_LIST",
                "DS_ITEM_BOM_LIST",
                "DS_DEV_SCH",
                "DS_SEC_PROCESS",
                "PO_MTR_APPLY",
                "PO_MTR_BOM_SUM",
                "PO_MTR_BOM_SUM_NEW",
                "ITEM_CYCLE",
                "PO_PRODUCT_MTR_INFO",
                "PDC_DELAY_PER_FACTORY",
                "PDC_DELAY_PER_QUARTER",
                "PDC_TRANSIT_DAY",
                "PDC_TRANSIT_FACTORY",
                "PDC_TRANSIT_STYLE",
                "PDC_TRANSIT_SEASON",
                "PDC_TRANSIT_PO_SKC",
                "PDC_STORAGE_SEASON",
                "PO_PRODUCT_SEASON",
                "PO_PLN_LIMIT_STYLE",
                "PDC_RQT_INTERNAL",
                "PDC_STORAGE_RETURN_INTERNAL",
                "PDC_SCH",
                "PDC_SCH_NEW",
                "PDC_STORAGE_DAY",
                "PDC_STORAGE_WEEK",
                "VD_PLAN_ACTUAL",
                "VD_STORAGE_ORDER_SUM",
                "VD_STORAGE_ORDER_SUM_AMT"
            })
    void queryExecutable(String defCode) {
        Map<String, Object> r = assertDoesNotThrow(
                () -> engine.query(defCode, buildParams(defCode), 1, 10, null, null),
                "报表 " + defCode + " 的 SQL 必须能在 MySQL 上执行");

        assertNotNull(r.get("records"), "应返回 records");
        assertNotNull(r.get("total"), "应返回 total");
        assertNotNull(r.get("columns"), "应返回列配置");
        assertFalse(((List<?>) r.get("columns")).isEmpty(), "列配置不应为空");
    }

    @ParameterizedTest(name = "报表 {0} 可导出 CSV")
    @ValueSource(
            strings = {
                "PDC_DELAY",
                "PO_ITEM_SKU",
                "DS_ITEM_DATA",
                "MTR_INV",
                "PDC_STORAGE_ORDER",
                "PDC_STORAGE_ORDER_SUM",
                "FNC_ACCOUNT_DETAIL",
                "PO_PROGRESS",
                "VD_MTR_CROSS",
                "PDC_CAPACITY_MONITOR",
                "FNC_PAY_UN_IN_AMT",
                "FNC_PAY_UN_IN_DETAIL",
                "FNC_ACCOUNT_PUR",
                "FNC_PREPAY_DETAIL",
                "PO_RPT_PRODUCT",
                "PO_ITEM_MTR_CYCLE",
                "PO_MTR_DEV_DATA",
                "PO_ITEM_MTR_REVIEW",
                "CST_NO_MTR_PRICE",
                "WARN_PRODUCTION",
                "WARN_DESIGN_DEV_DETAIL",
                "WARN_DESIGN_DEV_SUMMARY",
                "WARN_CAPACITY_MATCH",
                "MTR_INV_TRANSACTION",
                "VD_PDC_SCH",
                "VD_STORAGE_ORDER",
                "VD_PDC_RTQ",
                "VD_STORAGE_RETURN",
                "VD_FOB_ORDER",
                "PDC_TRANSIT_SKC",
                "PDC_STORAGE_BY_VENDOR_MONTH",
                "PDC_DELAY_PER",
                "PDC_CYCLE",
                "PDC_PO_ITEM_DETAIL",
                "PDC_PO_ITEM_PROCESS",
                "PDC_PREPARE",
                "PDC_ORDER_ALLOT",
                "PDC_KPI_UNNORMAL",
                "PDC_STORAGE_MONTH",
                "CST_DEV_BOM_COST",
                "CST_ITEM_BOM_COST",
                "CST_ITEM_BOM_COST_NEW",
                "CST_MTR_PRICE_VARIANCE",
                "PDC_STORAGE_ORDER_SUM_AMT",
                "PO_PLAN_AND_PRODUCT",
                "PDC_MARKUP_DETAIL",
                "PDC_MARKUP_VD_SUM",
                "PDC_TRANSIT_WEEK",
                "PO_VD_MTR_USE",
                "DS_DEV_BOM_LIST",
                "DS_BOM_LIST",
                "DS_BOM_TY_LIST",
                "DS_ITEM_BOM_LIST",
                "DS_DEV_SCH",
                "DS_SEC_PROCESS",
                "PO_MTR_APPLY",
                "PO_MTR_BOM_SUM",
                "PO_MTR_BOM_SUM_NEW",
                "ITEM_CYCLE",
                "PO_PRODUCT_MTR_INFO",
                "PDC_DELAY_PER_FACTORY",
                "PDC_DELAY_PER_QUARTER",
                "PDC_TRANSIT_DAY",
                "PDC_TRANSIT_FACTORY",
                "PDC_TRANSIT_STYLE",
                "PDC_TRANSIT_SEASON",
                "PDC_TRANSIT_PO_SKC",
                "PDC_STORAGE_SEASON",
                "PO_PRODUCT_SEASON",
                "PO_PLN_LIMIT_STYLE",
                "PDC_RQT_INTERNAL",
                "PDC_STORAGE_RETURN_INTERNAL",
                "PDC_SCH",
                "PDC_SCH_NEW",
                "PDC_STORAGE_DAY",
                "PDC_STORAGE_WEEK",
                "VD_PLAN_ACTUAL",
                "VD_STORAGE_ORDER_SUM",
                "VD_STORAGE_ORDER_SUM_AMT"
            })
    void exportExecutable(String defCode) {
        byte[] csv = assertDoesNotThrow(
                () -> engine.exportCsv(defCode, buildParams(defCode), 100), "报表 " + defCode + " 应可导出");
        assertTrue(csv.length > 3, "CSV 至少含 BOM 与表头");
    }

    @ParameterizedTest(name = "报表 {0} 可导出 Excel")
    @ValueSource(
            strings = {
                "PDC_DELAY",
                "PO_ITEM_SKU",
                "DS_ITEM_DATA",
                "MTR_INV",
                "PDC_STORAGE_ORDER",
                "PDC_STORAGE_ORDER_SUM",
                "FNC_ACCOUNT_DETAIL",
                "PO_PROGRESS",
                "VD_MTR_CROSS",
                "PDC_CAPACITY_MONITOR",
                "FNC_PAY_UN_IN_AMT",
                "FNC_PAY_UN_IN_DETAIL",
                "FNC_ACCOUNT_PUR",
                "FNC_PREPAY_DETAIL",
                "PO_RPT_PRODUCT",
                "PO_ITEM_MTR_CYCLE",
                "PO_MTR_DEV_DATA",
                "PO_ITEM_MTR_REVIEW",
                "CST_NO_MTR_PRICE",
                "WARN_PRODUCTION",
                "WARN_DESIGN_DEV_DETAIL",
                "WARN_DESIGN_DEV_SUMMARY",
                "WARN_CAPACITY_MATCH",
                "MTR_INV_TRANSACTION",
                "VD_PDC_SCH",
                "VD_STORAGE_ORDER",
                "VD_PDC_RTQ",
                "VD_STORAGE_RETURN",
                "VD_FOB_ORDER",
                "PDC_TRANSIT_SKC",
                "PDC_STORAGE_BY_VENDOR_MONTH",
                "PDC_DELAY_PER",
                "PDC_CYCLE",
                "PDC_PO_ITEM_DETAIL",
                "PDC_PO_ITEM_PROCESS",
                "PDC_PREPARE",
                "PDC_ORDER_ALLOT",
                "PDC_KPI_UNNORMAL",
                "PDC_STORAGE_MONTH",
                "CST_DEV_BOM_COST",
                "CST_ITEM_BOM_COST",
                "CST_ITEM_BOM_COST_NEW",
                "CST_MTR_PRICE_VARIANCE",
                "PDC_STORAGE_ORDER_SUM_AMT",
                "PO_PLAN_AND_PRODUCT",
                "PDC_MARKUP_DETAIL",
                "PDC_MARKUP_VD_SUM",
                "PDC_TRANSIT_WEEK",
                "PO_VD_MTR_USE",
                "DS_DEV_BOM_LIST",
                "DS_BOM_LIST",
                "DS_BOM_TY_LIST",
                "DS_ITEM_BOM_LIST",
                "DS_DEV_SCH",
                "DS_SEC_PROCESS",
                "PO_MTR_APPLY",
                "PO_MTR_BOM_SUM",
                "PO_MTR_BOM_SUM_NEW",
                "ITEM_CYCLE",
                "PO_PRODUCT_MTR_INFO",
                "PDC_DELAY_PER_FACTORY",
                "PDC_DELAY_PER_QUARTER",
                "PDC_TRANSIT_DAY",
                "PDC_TRANSIT_FACTORY",
                "PDC_TRANSIT_STYLE",
                "PDC_TRANSIT_SEASON",
                "PDC_TRANSIT_PO_SKC",
                "PDC_STORAGE_SEASON",
                "PO_PRODUCT_SEASON",
                "PO_PLN_LIMIT_STYLE",
                "PDC_RQT_INTERNAL",
                "PDC_STORAGE_RETURN_INTERNAL",
                "PDC_SCH",
                "PDC_SCH_NEW",
                "PDC_STORAGE_DAY",
                "PDC_STORAGE_WEEK",
                "VD_PLAN_ACTUAL",
                "VD_STORAGE_ORDER_SUM",
                "VD_STORAGE_ORDER_SUM_AMT"
            })
    void exportExcelExecutable(String defCode) {
        byte[] xlsx = assertDoesNotThrow(
                () -> engine.exportExcel(defCode, buildParams(defCode), 100), "报表 " + defCode + " 应可导出 Excel");
        // xlsx 是 zip 容器，起始魔数 PK\x03\x04
        assertTrue(xlsx.length > 4, "xlsx 不应为空");
        assertEquals((byte) 'P', xlsx[0], "xlsx 魔数应为 PK");
        assertEquals((byte) 'K', xlsx[1], "xlsx 魔数应为 PK");
    }

    @Test
    @DisplayName("报表清单覆盖已注册的 4 个报表")
    void listAll() {
        List<Map<String, Object>> all = engine.listDefinitions(null);
        List<String> codes =
                all.stream().map(m -> String.valueOf(m.get("defCode"))).toList();
        for (String c : REGISTERED) {
            assertTrue(codes.contains(c), "清单应含 " + c + "，实际: " + codes);
        }
    }

    @Test
    @DisplayName("按域筛选：design 域只返回款式资料")
    void listByDomain() {
        List<Map<String, Object>> design = engine.listDefinitions("design");
        assertFalse(design.isEmpty(), "design 域应有报表");
        assertTrue(design.stream().allMatch(m -> "design".equals(m.get("domainCode"))));
    }

    @Test
    @DisplayName("定义详情含参数与列配置")
    void definitionDetail() {
        // PDC_DELAY 有 4 个可选参数、16 列
        Map<String, Object> d = engine.getDefinition("PDC_DELAY");
        assertEqualsCount(4, (List<?>) d.get("params"), "参数个数");
        assertEqualsCount(16, (List<?>) d.get("columns"), "列个数");
        assertTrue(String.valueOf(d.get("sourceMenuUrl")).contains("/rpt/pdcdelay"), "应保留原菜单 URL 以便追溯");
    }

    /**
     * 为有必填参数的报表提供最小可用条件。
     * <p>产能监控要求月份区间必填（原系统「月份区间不能为空」）。
     */
    private static Map<String, Object> buildParams(String defCode) {
        Map<String, Object> p = new HashMap<>();
        if (defCode.startsWith("VD_")) {
            // 门户报表必须限定供应商范围
            p.put("vdId", "rpt-test-vd");
        }
        if ("PDC_CAPACITY_MONITOR".equals(defCode)) {
            p.put("dateFrom", "2020-01-01");
            p.put("dateTo", "2030-01-01");
        }
        // 计划与生产对比：下单月份区间必填（原系统「月份区间不能为空」）
        if ("PO_PLAN_AND_PRODUCT".equals(defCode)) {
            p.put("dateFrom", "2000-01");
            p.put("dateTo", "2099-12");
        }
        // 在途报表(周)：年份必填
        if ("PDC_TRANSIT_WEEK".equals(defCode)) {
            p.put("invYear", 2026);
        }
        if ("VD_PLAN_ACTUAL".equals(defCode)) {
            p.put("invMonth", "2026-01");
        }
        if ("PDC_STORAGE_DAY".equals(defCode)) {
            p.put("invMonth", "2026-01");
        }
        return p;
    }

    private static void assertEqualsCount(int expected, List<?> actual, String what) {
        org.junit.jupiter.api.Assertions.assertEquals(
                expected, actual.size(), what + " 期望 " + expected + " 实际 " + actual.size());
    }
}
