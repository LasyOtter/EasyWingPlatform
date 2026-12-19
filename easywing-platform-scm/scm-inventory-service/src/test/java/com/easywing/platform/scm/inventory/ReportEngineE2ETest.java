package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.inventory.entity.RptDefinition;
import com.easywing.platform.scm.inventory.mapper.InventoryTestFixtureMapper;
import com.easywing.platform.scm.inventory.mapper.RptDefinitionMapper;
import com.easywing.platform.scm.inventory.service.ReportEngineService;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 通用报表引擎 端到端测试
 * <p>
 * 验证「SQL + 参数 + 列配置」驱动的报表能力：
 * 参数绑定、必填校验、默认值、分页、排序白名单（注入防护）、
 * 合计行与 CSV 导出。夹具用 {@code rpte-} 前缀，前后清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class ReportEngineE2ETest {

    private static final String P = "rpte-";

    @Autowired
    private ReportEngineService engine;

    @Autowired
    private RptDefinitionMapper definitionMapper;

    @Autowired
    private InventoryTestFixtureMapper fixture;

    @BeforeEach
    @AfterEach
    void clean() {
        // 只清理本测试造的定义（DefCode 以 rpte- 开头），
        // 绝不 delete(null)——否则会清空 rpt-definitions*.sql 导入的业务报表定义，
        // 导致 RptDefinitionsE2ETest 在同批运行时找不到报表。
        definitionMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<
                        com.easywing.platform.scm.inventory.entity.RptDefinition>()
                .likeRight(com.easywing.platform.scm.inventory.entity.RptDefinition::getDefCode, P));
        fixture.deleteColorsByPrefix(P);
    }

    /** 造一个以 BASE_Color 为数据源的报表定义 */
    private void defineReport(String code) {
        fixture.deleteColorsByPrefix(P);
        for (int i = 1; i <= 5; i++) {
            fixture.insertColor(P + "c" + i, "颜色" + i, P + "code" + i);
        }
        RptDefinition d = new RptDefinition();
        d.setDefCode(code);
        d.setDefName("颜色清单测试报表");
        d.setDomainCode("test");
        d.setSqlText(
                """
                SELECT c.Id AS colorId, c.Name AS colorName, c.Code AS colorCode
                FROM BASE_Color c
                WHERE c.Code LIKE :keyword
                  AND (:onlyEnabled IS NULL OR c.IsEnabled = :onlyEnabled)
                """);
        d.setParamSchema(
                """
                [{"name":"keyword","label":"编码关键字","type":"text","required":true},
                 {"name":"onlyEnabled","label":"仅启用","type":"number","required":false}]
                """);
        d.setColumnSchema(
                """
                [{"prop":"colorId","label":"颜色ID"},
                 {"prop":"colorName","label":"颜色名称","summable":false},
                 {"prop":"colorCode","label":"编码"}]
                """);
        d.setDefaultSort("colorCode ASC");
        d.setSupportExport(true);
        d.setEnabled(true);
        d.setId(P + "def-" + code);
        definitionMapper.insert(d);
    }

    @Test
    @DisplayName("按参数过滤并分页：total 与 records 正确")
    void queryWithParams() {
        defineReport(P + "r1");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");

        Map<String, Object> r = engine.query(P + "r1", p, 1, 2, null, null);
        assertEquals(5, ((Number) r.get("total")).intValue(), "命中 5 条");
        assertEquals(2, ((List<?>) r.get("records")).size(), "每页 2 条");
        assertEquals(1, ((Number) r.get("page")).intValue());
    }

    @Test
    @DisplayName("分页第 3 页返回剩余 1 条")
    void queryLastPage() {
        defineReport(P + "r2");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");
        Map<String, Object> r = engine.query(P + "r2", p, 3, 2, null, null);
        assertEquals(1, ((List<?>) r.get("records")).size());
    }

    @Test
    @DisplayName("未传必填参数 → 拒绝")
    void rejectMissingRequired() {
        defineReport(P + "r3");
        BizException ex =
                assertThrows(BizException.class, () -> engine.query(P + "r3", new HashMap<>(), 1, 20, null, null));
        assertTrue(ex.getMessage().contains("查询条件必填"), ex.getMessage());
    }

    @Test
    @DisplayName("空字符串视为未传 → 触发必填校验")
    void blankCountsAsMissing() {
        defineReport(P + "r4");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", "   ");
        BizException ex = assertThrows(BizException.class, () -> engine.query(P + "r4", p, 1, 20, null, null));
        assertTrue(ex.getMessage().contains("查询条件必填"), ex.getMessage());
    }

    @Test
    @DisplayName("可选参数为 null 时条件失效，返回全部")
    void optionalParamNull() {
        defineReport(P + "r5");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");
        Map<String, Object> r = engine.query(P + "r5", p, 1, 20, null, null);
        assertEquals(5, ((Number) r.get("total")).intValue(), "onlyEnabled 为 null 不加限制");
    }

    @Test
    @DisplayName("排序白名单：合法列生效，非法列被忽略不报错")
    void sortWhitelist() {
        defineReport(P + "r6");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");

        Map<String, Object> asc = engine.query(P + "r6", p, 1, 5, "colorCode", "asc");
        assertNotNull(asc.get("records"));

        // 注入尝试：非法排序字段应被忽略，而不是拼进 SQL
        Map<String, Object> inj = engine.query(P + "r6", p, 1, 5, "colorCode; DROP TABLE BASE_Color --", "asc");
        assertEquals(5, ((Number) inj.get("total")).intValue(), "注入排序应被忽略");
    }

    @Test
    @DisplayName("SQL 注入参数值被绑定而非拼接")
    void parameterInjectionSafe() {
        defineReport(P + "r7");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", "' OR 1=1 --");
        Map<String, Object> r = engine.query(P + "r7", p, 1, 20, null, null);
        assertEquals(0, ((Number) r.get("total")).intValue(), "注入串应作为字面值匹配不到数据");
        // 表仍在
        long still = fixture.countAllColors();
        assertNotNull(still);
    }

    @Test
    @DisplayName("停用报表不可查询")
    void disabledReportRejected() {
        defineReport(P + "r8");
        definitionMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<RptDefinition>()
                        .eq(RptDefinition::getDefCode, P + "r8")
                        .set(RptDefinition::getEnabled, false));
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");
        BizException ex = assertThrows(BizException.class, () -> engine.query(P + "r8", p, 1, 20, null, null));
        assertTrue(ex.getMessage().contains("报表已停用"), ex.getMessage());
    }

    @Test
    @DisplayName("不存在的报表 → 404")
    void unknownReport() {
        BizException ex =
                assertThrows(BizException.class, () -> engine.query(P + "nope", new HashMap<>(), 1, 20, null, null));
        assertTrue(ex.getMessage().contains("报表不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("导出 CSV：含 UTF-8 BOM 与中文表头")
    void exportCsv() {
        defineReport(P + "r9");
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");
        byte[] csv = engine.exportCsv(P + "r9", p, 100);

        assertTrue(csv.length > 3);
        assertEquals((byte) 0xEF, csv[0]);
        assertEquals((byte) 0xBB, csv[1]);
        assertEquals((byte) 0xBF, csv[2]);

        String text = new String(csv, 3, csv.length - 3, StandardCharsets.UTF_8);
        assertTrue(
                text.startsWith("颜色ID,颜色名称,编码"),
                "表头应使用中文 label，实际: " + text.lines().findFirst().orElse(""));
        assertEquals(6, text.lines().count(), "1 行表头 + 5 行数据");
    }

    @Test
    @DisplayName("不支持导出的报表 → 拒绝")
    void exportDisabled() {
        defineReport(P + "r10");
        definitionMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<RptDefinition>()
                        .eq(RptDefinition::getDefCode, P + "r10")
                        .set(RptDefinition::getSupportExport, false));
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", P + "%");
        BizException ex = assertThrows(BizException.class, () -> engine.exportCsv(P + "r10", p, 100));
        assertTrue(ex.getMessage().contains("不支持导出"), ex.getMessage());
    }

    @Test
    @DisplayName("报表清单与定义详情可读")
    void listAndDetail() {
        defineReport(P + "r11");
        List<Map<String, Object>> list = engine.listDefinitions("test");
        assertFalse(list.isEmpty());
        assertEquals(P + "r11", list.get(0).get("defCode"));

        Map<String, Object> detail = engine.getDefinition(P + "r11");
        assertEquals("颜色清单测试报表", detail.get("defName"));
        assertFalse(((List<?>) detail.get("params")).isEmpty(), "应返回参数配置");
        assertEquals(3, ((List<?>) detail.get("columns")).size(), "应返回列配置");
    }
}
