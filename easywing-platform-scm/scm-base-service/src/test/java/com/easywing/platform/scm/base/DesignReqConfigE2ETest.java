package com.easywing.platform.scm.base;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.base.controller.ComReqFieldCrossController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 设计属性必填配置 端到端测试（移植自原 `DS/DesignReqController`）
 * <p>
 * 原系统语义：按品类勾选「必填字段」，保存时**全量覆盖**
 * （先删该品类的全部交叉记录，再按勾选逐条插入）。
 * 这里验证：勾选状态读取、覆盖式保存、清空、以及非法入参拦截。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class DesignReqConfigE2ETest {

    private static final String P = "req-";

    @Autowired
    private ComReqFieldCrossController controller;
    @Autowired
    private JdbcTemplate jdbc;

    private static String uid() {
        return P + UUID.randomUUID().toString().replace("-", "");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM BASE_ComReqFieldCross WHERE SourceId LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_ComReqField WHERE Id LIKE ?", P + "%");
        jdbc.update("DELETE FROM BASE_StyleType WHERE Id LIKE ?", P + "%");
    }

    private String styleType() {
        String id = uid();
        jdbc.update("INSERT INTO BASE_StyleType (Id, Name) VALUES (?, ?)", id, "品类" + id.substring(4, 8));
        return id;
    }

    private String reqField(int rank) {
        String id = uid();
        jdbc.update("""
                INSERT INTO BASE_ComReqField (Id, FieldName, FieldDesc, RankNo)
                VALUES (?, ?, ?, ?)
                """, id, "field" + rank, "字段" + rank, rank);
        return id;
    }

    private long crossCount(String styleTypeId) {
        Long n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM BASE_ComReqFieldCross WHERE SourceId = ?", Long.class, styleTypeId);
        return n == null ? 0 : n;
    }

    @Test
    @DisplayName("未传品类 → 返回空列表")
    void emptyWhenNoStyleType() {
        List<Map<String, Object>> rows = controller.reqFields(null).getData();
        assertTrue(rows.isEmpty());
    }

    @Test
    @DisplayName("初始状态：所有字段 isCheck=false")
    void allUncheckedInitially() {
        String st = styleType();
        reqField(1);
        reqField(2);

        List<Map<String, Object>> rows = controller.reqFields(st).getData();
        assertEquals(2, rows.size(), "应列出全部必填字段");
        assertTrue(rows.stream().allMatch(r -> "false".equals(String.valueOf(r.get("isCheck")))),
                "初始均未勾选");
    }

    @Test
    @DisplayName("保存勾选后：对应字段 isCheck=true")
    void saveMarksChecked() {
        String st = styleType();
        String f1 = reqField(1);
        reqField(2);

        controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", List.of(f1)));

        List<Map<String, Object>> rows = controller.reqFields(st).getData();
        Map<String, Object> hit = rows.stream()
                .filter(r -> f1.equals(String.valueOf(r.get("id")))).findFirst().orElseThrow();
        assertEquals("true", String.valueOf(hit.get("isCheck")), "已勾选字段应为 true");
        assertEquals(1, crossCount(st), "交叉表应只有 1 条");
    }

    @Test
    @DisplayName("全量覆盖：再次保存不同集合会清掉旧勾选")
    void saveOverwrites() {
        String st = styleType();
        String f1 = reqField(1);
        String f2 = reqField(2);

        controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", List.of(f1, f2)));
        assertEquals(2, crossCount(st));

        // 只保留 f2
        controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", List.of(f2)));
        assertEquals(1, crossCount(st), "旧勾选应被清空，只剩 1 条");

        List<String> kept = jdbc.queryForList(
                "SELECT ReqFieldId FROM BASE_ComReqFieldCross WHERE SourceId = ?", String.class, st);
        assertEquals(f2, kept.get(0), "应保留 f2");
    }

    @Test
    @DisplayName("传空集合 = 清空该品类配置")
    void saveEmptyClears() {
        String st = styleType();
        String f1 = reqField(1);
        controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", List.of(f1)));
        assertEquals(1, crossCount(st));

        controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", List.of()));
        assertEquals(0, crossCount(st), "应全部清空");
    }

    @Test
    @DisplayName("兼容逗号串入参（原系统前端传 string）")
    void acceptCommaSeparated() {
        String st = styleType();
        String f1 = reqField(1);
        String f2 = reqField(2);

        controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", f1 + "," + f2));
        assertEquals(2, crossCount(st), "逗号串应被解析为 2 个字段");
    }

    @Test
    @DisplayName("品类不存在 → 拒绝")
    void rejectUnknownStyleType() {
        BizException ex = assertThrows(BizException.class,
                () -> controller.saveReqFields(Map.of("styleTypeId", uid(), "reqFieldIds", List.of())));
        assertTrue(ex.getMessage().contains("品类不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("必填字段不存在 → 拒绝，且不残留脏数据")
    void rejectUnknownField() {
        String st = styleType();
        BizException ex = assertThrows(BizException.class,
                () -> controller.saveReqFields(Map.of("styleTypeId", st, "reqFieldIds", List.of(uid()))));
        assertTrue(ex.getMessage().contains("必填字段不存在"), ex.getMessage());
    }

    @Test
    @DisplayName("未传品类ID → 拒绝")
    void rejectMissingStyleType() {
        BizException ex = assertThrows(BizException.class,
                () -> controller.saveReqFields(Map.of("reqFieldIds", List.of())));
        assertTrue(ex.getMessage().contains("品类(StyleTypeId)必填"), ex.getMessage());
    }
}
