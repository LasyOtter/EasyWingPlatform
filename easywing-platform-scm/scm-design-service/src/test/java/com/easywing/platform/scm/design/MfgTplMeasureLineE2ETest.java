package com.easywing.platform.scm.design;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.design.controller.DesignMfgTplHeaderController;
import com.easywing.platform.scm.design.entity.DesignMfgSizeHeader;
import com.easywing.platform.scm.design.entity.DesignMfgTplHeader;
import com.easywing.platform.scm.design.entity.DesignMfgTplMeasureLine;
import com.easywing.platform.scm.design.service.DesignMfgSizeHeaderService;
import com.easywing.platform.scm.design.service.DesignMfgTplHeaderService;
import com.easywing.platform.scm.design.service.DesignMfgTplMeasureLineService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 款式工艺尺寸模板 + 明细 + 「从模板复制」端到端测试。
 * <p>验证：模板编码唯一、明细按 RankNo 返回、复制到款号尺寸后明细条数一致且可覆盖。
 */
@SpringBootTest
class MfgTplMeasureLineE2ETest {

    private static final String P = "mtl-";

    @Autowired private DesignMfgTplHeaderController tplController;
    @Autowired private DesignMfgTplHeaderService tplService;
    @Autowired private DesignMfgTplMeasureLineService lineService;
    @Autowired private DesignMfgSizeHeaderService sizeService;
    @Autowired private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM DS_DesignMfgSizeLine WHERE HeadId IN "
                + "(SELECT HeadId FROM DS_DesignMfgSizeHeader WHERE DsId LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgSizeHeader WHERE DsId LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgTplMeasureLine WHERE HeadId IN "
                + "(SELECT HeadId FROM DS_DesignMfgTplHeader WHERE Code LIKE ?)", P + "%");
        jdbc.update("DELETE FROM DS_DesignMfgTplHeader WHERE Code LIKE ?", P + "%");
        jdbc.update("DELETE FROM DS_Design WHERE Id LIKE ?", P + "%");
    }

    private DesignMfgTplHeader tpl(String code) {
        DesignMfgTplHeader h = new DesignMfgTplHeader();
        h.setName(P + "模板" + code);
        h.setCode(code);
        h.setIsEnabled(true);
        tplService.save(h);
        return h;
    }

    private void line(String headId, String part, int rank) {
        DesignMfgTplMeasureLine l = new DesignMfgTplMeasureLine();
        l.setHeadId(headId);
        l.setMeasurePart(part);
        l.setMeasureMethod(P + "平量");
        l.setRankNo(rank);
        lineService.save(l);
    }

    @Test
    @DisplayName("模板编码唯一；明细按 RankNo 升序返回")
    void tplAndLines() {
        DesignMfgTplHeader h = tpl(P + "T001");

        DesignMfgTplHeader dup = new DesignMfgTplHeader();
        dup.setName(P + "重复");
        dup.setCode(P + "T001");
        BizException e = assertThrows(BizException.class, () -> tplService.save(dup));
        assertTrue(e.getMessage().contains("已存在"));

        line(h.getHeadId(), P + "胸围", 2);
        line(h.getHeadId(), P + "衣长", 1);

        var lines = tplController.lines(h.getHeadId()).getData();
        assertEquals(2, lines.size());
        assertEquals(P + "衣长", lines.get(0).get("measurePart"), "应按 RankNo 升序");
    }

    @Test
    @DisplayName("「从模板复制」按模板明细填充款号尺寸，重复复制为覆盖式")
    void copyFromTemplate() {
        DesignMfgTplHeader h = tpl(P + "T002");
        line(h.getHeadId(), P + "胸围", 1);
        line(h.getHeadId(), P + "腰围", 2);
        line(h.getHeadId(), P + "衣长", 3);

        String dsId = uid();
        jdbc.update("""
                INSERT INTO DS_Design (Id, DesignCode, Designer, StyleType1, CreateDate)
                VALUES (?, ?, ?, ?, NOW())
                """, dsId, P + "款号", P + "设计师", P + "st1");

        DesignMfgSizeHeader size = new DesignMfgSizeHeader();
        size.setDsId(dsId);
        sizeService.save(size);

        int copied = sizeService.copyFromTemplate(size.getHeadId(), h.getHeadId());
        assertEquals(3, copied);
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_DesignMfgSizeLine WHERE HeadId = ?", Integer.class, size.getHeadId());
        assertEquals(3, n);

        // 再复制一次仍是 3 条（覆盖式，不叠加）
        sizeService.copyFromTemplate(size.getHeadId(), h.getHeadId());
        Integer n2 = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DS_DesignMfgSizeLine WHERE HeadId = ?", Integer.class, size.getHeadId());
        assertEquals(3, n2);
    }
}
