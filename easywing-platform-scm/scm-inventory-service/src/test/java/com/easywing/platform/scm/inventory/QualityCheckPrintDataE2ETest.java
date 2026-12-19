package com.easywing.platform.scm.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.inventory.controller.QualityCheckController;
import com.easywing.platform.scm.inventory.entity.QualityCheck;
import com.easywing.platform.scm.inventory.mapper.InventoryTestFixtureMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 物料质检报告打印数据 端到端测试（原 {@code Print_QTReport}）。
 * <p>直接调用 Controller，验证检查项按 RankNo 排序、结果字段完整回传。
 * 夹具统一使用 {@code prq-} 前缀（4 + 32 位 UUID = 36，匹配 char(36) 主键）。
 */
@SpringBootTest
class QualityCheckPrintDataE2ETest {

    private static final String P = "prq-";

    @Autowired
    private QualityCheckController controller;

    @Autowired
    private InventoryTestFixtureMapper fixture;

    private String headId;
    private String item1Id;
    private String item2Id;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        fixture.deleteQualityCheckItemResultsByPrefix(P);
        fixture.deleteQualityCheckItemsByPrefix(P);
        fixture.deleteQualityChecksByPrefix(P);
    }

    private void seed() {
        headId = uid();
        item1Id = uid();
        item2Id = uid();

        fixture.insertQualityCheck(headId, uid(), "成分");
        fixture.insertQualityCheckItem(item2Id, headId, "缩水率", "水洗法", "≤3%", "物理", 2);
        fixture.insertQualityCheckItem(item1Id, headId, "成分含量", "化学分析法", "棉≥95%", "成分", 1);

        fixture.insertQualityCheckItemResult(uid(), headId, item2Id, "2.8%", "合格", "第二项", "tester");
        fixture.insertQualityCheckItemResult(uid(), headId, item1Id, "棉96%", "合格", "第一项", "tester");
    }

    private static Object ignoreCase(Map<?, ?> map, String key) {
        for (Map.Entry<?, ?> e : map.entrySet()) {
            if (key.equals(String.valueOf(e.getKey()))) {
                return e.getValue();
            }
        }
        return null;
    }

    @Test
    @DisplayName("质检报告打印：抬头完整、明细按 RankNo 排序且字段齐全")
    void printDataReturnsSortedRows() {
        seed();

        Map<String, Object> data = controller.printData(headId).getData();
        assertNotNull(data);
        QualityCheck head = (QualityCheck) data.get("head");
        assertEquals(headId, head.getId());
        assertEquals("棉", head.getMtrIngredient());
        assertEquals(180.5, head.getKgPerMeter(), 0.001);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("rows");
        assertEquals(2, rows.size());
        assertEquals("成分含量", ignoreCase(rows.get(0), "checkItem"));
        assertEquals("棉96%", ignoreCase(rows.get(0), "checkValue"));
        assertEquals("缩水率", ignoreCase(rows.get(1), "checkItem"));
        assertEquals("2.8%", ignoreCase(rows.get(1), "checkValue"));
    }

    @Test
    @DisplayName("质检报告打印：质检单不存在时报错")
    void printDataNotFound() {
        BizException ex = assertThrows(BizException.class, () -> controller.printData(uid()));
        assertTrue(ex.getMessage().contains("质检单不存在"), ex.getMessage());
    }
}
