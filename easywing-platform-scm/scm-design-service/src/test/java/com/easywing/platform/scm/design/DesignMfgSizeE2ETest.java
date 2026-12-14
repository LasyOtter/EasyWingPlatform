package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.entity.DesignMfgSizeHeader;
import com.easywing.platform.scm.design.service.DesignMfgSizeHeaderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 款号工艺尺寸 端到端测试（移植自原 `DS/DesignMfgController`）
 * <p>
 * 覆盖原系统核心行为：
 * <ol>
 *   <li>设计款号必须存在</li>
 *   <li>同一设计只能有一条尺码头</li>
 *   <li>**按品类尺寸模板复制尺寸明细**（原 _Add 的事务核心）</li>
 *   <li>模板缺失/为空时拒绝</li>
 *   <li>删除时级联清理尺寸明细</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class DesignMfgSizeE2ETest {

    private static final String P = "mfg-";

    @Autowired
    private DesignMfgSizeHeaderService service;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_DesignMfgSizeLine WHERE HeadId IN "
                + "(SELECT HeadId FROM DS_DesignMfgSizeHeader WHERE DsId LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgSizeHeader WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgTplMeasureLine WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgTplHeader WHERE HeadId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
    }

    private String design() {
        String id = uid();
        jdbc.update("INSERT INTO DS_Design (Id, DesignCode) VALUES (?, ?)",
                id, "DC" + id.substring(4, 12));
        return id;
    }

    /** 造一个品类尺寸模板（含 n 行测量部位） */
    private String template(String... parts) {
        String headId = uid();
        jdbc.update("INSERT INTO DS_DesignMfgTplHeader (HeadId, Name, Code) VALUES (?, ?, ?)",
                headId, "模板" + headId.substring(4, 8), "TPL" + headId.substring(4, 8));
        int rank = 1;
        for (String p : parts) {
            jdbc.update("""
                    INSERT INTO DS_DesignMfgTplMeasureLine (LineId, HeadId, MeasurePart, MeasureMethod, RankNo)
                    VALUES (?, ?, ?, ?, ?)
                    """, uid(), headId, p, "平量", rank++);
        }
        return headId;
    }

    private DesignMfgSizeHeader header(String dsId) {
        DesignMfgSizeHeader e = new DesignMfgSizeHeader();
        e.setDsId(dsId);
        return e;
    }

    private long lineCount(String headId) {
        Long n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_DesignMfgSizeLine WHERE HeadId = ?", Long.class, headId);
        return n == null ? 0 : n;
    }

    @Test
    @DisplayName("正常新增尺码头")
    void saveHeader() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        assertNotNull(service.getById(e.getHeadId()).getHeadId());
    }

    @Test
    @DisplayName("设计款号不存在 → 拒绝")
    void rejectUnknownDesign() {
        BizException ex = assertThrows(BizException.class, () -> service.save(header(uid())));
        assertTrue(ex.getMessage().contains("找不到设计款号"), ex.getMessage());
    }

    @Test
    @DisplayName("同一设计重复建尺码头 → 拒绝")
    void rejectDuplicate() {
        String dsId = design();
        service.save(header(dsId));
        BizException ex = assertThrows(BizException.class, () -> service.save(header(dsId)));
        assertTrue(ex.getMessage().contains("不能重复添加"), ex.getMessage());
    }

    @Test
    @DisplayName("按模板复制尺寸明细：行数与内容正确")
    void copyFromTemplate() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        String tpl = template("胸围", "肩宽", "衣长");

        int copied = service.copyFromTemplate(e.getHeadId(), tpl);
        assertEquals(3, copied, "应复制 3 行");
        assertEquals(3, lineCount(e.getHeadId()));

        List<String> parts = jdbc.queryForList(
                "SELECT MeasurePart FROM DS_DesignMfgSizeLine WHERE HeadId = ? ORDER BY RankNo",
                String.class, e.getHeadId());
        assertEquals(List.of("胸围", "肩宽", "衣长"), parts, "测量部位应按模板顺序复制");
    }

    @Test
    @DisplayName("重复复制是覆盖而非叠加")
    void copyIsIdempotent() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        String tpl = template("胸围", "肩宽");

        service.copyFromTemplate(e.getHeadId(), tpl);
        service.copyFromTemplate(e.getHeadId(), tpl);
        assertEquals(2, lineCount(e.getHeadId()), "重复复制不应累加");
    }

    @Test
    @DisplayName("未指定模板 → 「品类标准中未添加款号尺码」")
    void rejectNoTemplate() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        BizException ex = assertThrows(BizException.class,
                () -> service.copyFromTemplate(e.getHeadId(), null));
        assertTrue(ex.getMessage().contains("品类标准中未添加款号尺码"), ex.getMessage());
    }

    @Test
    @DisplayName("模板不存在 → 拒绝")
    void rejectUnknownTemplate() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        BizException ex = assertThrows(BizException.class,
                () -> service.copyFromTemplate(e.getHeadId(), uid()));
        assertTrue(ex.getMessage().contains("尺寸工艺模板中没有数据"), ex.getMessage());
    }

    @Test
    @DisplayName("模板无明细行 → 拒绝")
    void rejectEmptyTemplate() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        String tpl = template(); // 无行
        BizException ex = assertThrows(BizException.class,
                () -> service.copyFromTemplate(e.getHeadId(), tpl));
        assertTrue(ex.getMessage().contains("尺寸工艺模板中没有数据"), ex.getMessage());
    }

    @Test
    @DisplayName("删除尺码头级联清理尺寸明细")
    void deleteCascadesLines() {
        DesignMfgSizeHeader e = header(design());
        service.save(e);
        service.copyFromTemplate(e.getHeadId(), template("胸围", "袖长"));
        assertEquals(2, lineCount(e.getHeadId()));

        service.removeById(e.getHeadId());
        assertEquals(0, lineCount(e.getHeadId()), "删除头应同时删除尺寸明细");
    }
}
