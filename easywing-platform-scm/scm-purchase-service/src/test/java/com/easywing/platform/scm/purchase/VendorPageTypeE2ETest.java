package com.easywing.platform.scm.purchase;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.purchase.service.VendorService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 供应商档案三视图 端到端测试（移植自原 {@code FNC/VDController}）
 * <p>
 * 原系统 {@code /fnc/vd/index}、{@code /scs}、{@code /ycl} **共用同一视图**，
 * 仅以 {@code PageType} 区分：SCS=生产商、YCL=原材料商、空=全部。
 * 过滤语义为 {@code CHARINDEX(@VdType, AttVal1) > 0}（类型名称模糊匹配）。
 * <p>
 * 新库公共数据是单表结构（{@code BASE_ComDataHeader}，{@code HeadCode} 为空是头），
 * 测试按该结构造类型编码与供应商，验证三视图筛选正确。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class VendorPageTypeE2ETest {

    private static final String P = "vt-";

    @Autowired
    private VendorService service;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM VD_Vendor WHERE VdCodeOld LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_ComDataHeader WHERE Code LIKE ?", P + "%");
    }

    /** 造一个供应商类型明细行（HeadCode 非空 = 明细），返回 Code 作为 VdType */
    private String vdType(String name, String attVal1) {
        String code = uid();
        jdbc.update("""
                INSERT INTO BASE_ComDataHeader (HeadId, Name, Code, HeadCode, AttVal1, IsEnabled)
                VALUES (?, ?, ?, ?, ?, 1)
                """, uid(), name, code, "H" + code, attVal1);
        return code;
    }

    /** 造一个供应商 */
    private String vendor(String vdCode, String shortName, String vdType) {
        String id = uid();
        jdbc.update("""
                INSERT INTO VD_Vendor (Id, VdCodeOld, VdName, VdShortName, VdType, IsEnabled)
                VALUES (?, ?, ?, ?, ?, 1)
                """, id, vdCode, shortName + "全称", shortName, vdType);
        return id;
    }

    @Test
    @DisplayName("不传 pageType → 返回全部供应商")
    void allWhenNoPageType() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        String t2 = vdType("原材料商", "," + P + "原材料商,");
        vendor(P + "V1", P + "甲厂", t1);
        vendor(P + "V2", P + "乙厂", t2);

        var r = service.pageByPageType(null, P + "V", 1, 20);
        assertEquals(2, r.getTotal());
    }

    @Test
    @DisplayName("SCS（生产商）只返回生产商")
    void scsFiltersProducer() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        String t2 = vdType("原材料商", "," + P + "原材料商,");
        vendor(P + "V3", P + "丙厂", t1);
        vendor(P + "V4", P + "丁厂", t2);

        var r = service.pageByPageType("生产商", P + "V", 1, 20);
        assertEquals(1, r.getTotal(), "只应命中生产商");
        assertEquals(P + "丙厂", ((Map<?, ?>) r.getRecords().get(0)).get("vdShortName"));
    }

    @Test
    @DisplayName("YCL（原材料商）只返回原材料商")
    void yclFiltersMaterial() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        String t2 = vdType("原材料商", "," + P + "原材料商,");
        vendor(P + "V5", P + "戊厂", t1);
        vendor(P + "V6", P + "己厂", t2);

        var r = service.pageByPageType("原材料商", P + "V", 1, 20);
        assertEquals(1, r.getTotal(), "只应命中原材料商");
        assertEquals(P + "己厂", ((Map<?, ?>) r.getRecords().get(0)).get("vdShortName"));
    }

    @Test
    @DisplayName("类型不存在 → 结果为空（原系统同样查不到）")
    void unknownTypeReturnsEmpty() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        vendor(P + "V7", P + "庚厂", t1);

        var r = service.pageByPageType("不存在的类型", null, 1, 20);
        assertEquals(0, r.getTotal());
    }

    @Test
    @DisplayName("列表回填 vdTypeName")
    void fillsTypeName() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        vendor(P + "V8", P + "辛厂", t1);

        var r = service.pageByPageType("生产商", P + "V", 1, 20);
        Map<?, ?> row = (Map<?, ?>) r.getRecords().get(0);
        assertEquals("生产商", row.get("vdTypeName"), "应回填类型名称");
    }

    @Test
    @DisplayName("关键字过滤适用")
    void keywordFilter() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        vendor(P + "V9", P + "壬厂", t1);

        assertEquals(1, service.pageByPageType("生产商", "壬厂", 1, 20).getTotal());
        assertEquals(0, service.pageByPageType("生产商", "别的名字", 1, 20).getTotal());
    }

    @Test
    @DisplayName("下拉选项只返回启用供应商")
    void optionsOnlyEnabled() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        vendor(P + "V10", P + "癸厂", t1);
        String disabledId = vendor(P + "V11", P + "停止厂", t1);
        jdbc.update("UPDATE VD_Vendor SET IsEnabled = 0 WHERE Id = ?", disabledId);

        List<Map<String, Object>> opts = service.listOptions("生产商", "厂");
        assertEquals(1, opts.size(), "停用的不应出现在下拉里");
        assertTrue(String.valueOf(opts.get(0).get("vdInfo")).contains(P + "癸厂"),
                "vdInfo 应为 编码_简称 格式");
    }

    @Test
    @DisplayName("分页生效")
    void pagination() {
        String t1 = vdType("生产商", "," + P + "生产商,");
        for (int i = 0; i < 3; i++) {
            vendor(P + "VP" + i, P + "厂" + i, t1);
        }
        var page1 = service.pageByPageType("生产商", P + "VP", 1, 2);
        assertEquals(3, page1.getTotal());
        assertEquals(2, page1.getRecords().size());

        var page2 = service.pageByPageType("生产商", P + "VP", 2, 2);
        assertEquals(1, page2.getRecords().size());
    }
}
