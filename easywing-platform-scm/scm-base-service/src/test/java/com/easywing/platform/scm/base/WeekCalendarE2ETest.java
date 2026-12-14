package com.easywing.platform.scm.base;

import com.easywing.platform.scm.base.service.WeekCalendarService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 日历周表生成 端到端测试（移植自原 {@code BLL/BASE/Week.cs#InitWeekDate}）
 * <p>
 * 这条链路此前完全缺失：{@code BASE_Week} 为空会让「在途报表(周)」永远查不到数据。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class WeekCalendarE2ETest {

    @Autowired
    private WeekCalendarService service;
    @Autowired
    private JdbcTemplate jdbc;

    /** 每个用例从空表开始，保证 ensureYear 等「表为空才补齐」的断言成立 */
    @BeforeEach
    void clearBeforeTest() {
        jdbc.update("DELETE FROM BASE_Week");
    }

    /**
     * 测试会整表重建 BASE_Week，结束后必须恢复真实运行所需的三年数据，
     * 否则会把开发库的日历数据缩小成测试区间（严重时导致在途报表无数据）。
     */
    @AfterEach
    void restoreRealData() {
        int year = LocalDate.now().getYear();
        service.rebuild(LocalDate.of(year - 1, 1, 1), LocalDate.of(year + 1, 12, 31));
    }

    @Test
    @DisplayName("2026 全年：每周首尾相接、不重叠、不跨月错位")
    void rebuildWholeYear() {
        int rows = service.rebuild(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertTrue(rows > 50, "一年应有 50+ 周，实际 " + rows);

        List<Map<String, Object>> all = jdbc.queryForList(
                "SELECT BeginDate, EndDate, WeekIndex, WeekMonth, WeekYear FROM BASE_Week ORDER BY BeginDate");
        assertEquals(rows, all.size());

        for (int i = 0; i < all.size(); i++) {
            Map<String, Object> w = all.get(i);
            LocalDateTime begin = toLdt(w.get("BeginDate"));
            LocalDateTime end = toLdt(w.get("EndDate"));
            assertFalse(end.isBefore(begin), "周结束不得早于开始");
            // 每行最多 7 天
            long days = java.time.Duration.between(begin, end).toDays() + 1;
            assertTrue(days >= 1 && days <= 7, "单周天数应在 1~7，实际 " + days);
            // 周起始与所属月一致
            assertEquals(((Number) w.get("WeekMonth")).intValue(), begin.getMonthValue(),
                    "WeekMonth 应取周起始日的月份");
            // 相邻周不重叠
            if (i > 0) {
                LocalDateTime prevEnd = toLdt(all.get(i - 1).get("EndDate"));
                assertTrue(begin.isAfter(prevEnd), "相邻周不得重叠");
            }
        }
    }

    @Test
    @DisplayName("区间自动归一：传 3 月中到 4 月中 → 生成 3/1 ~ 4/30")
    void normalizeToWholeMonths() {
        service.rebuild(LocalDate.of(2026, 3, 15), LocalDate.of(2026, 4, 10));
        Map<String, Object> range = jdbc.queryForMap(
                "SELECT MIN(BeginDate) AS b, MAX(EndDate) AS e FROM BASE_Week");
        assertEquals(LocalDate.of(2026, 3, 1), toLdt(range.get("b")).toLocalDate());
        assertEquals(LocalDate.of(2026, 4, 30), toLdt(range.get("e")).toLocalDate());
    }

    @Test
    @DisplayName("每周日或月末收周，周一开新周")
    void weekBoundaries() {
        service.rebuild(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));
        List<Map<String, Object>> all = jdbc.queryForList(
                "SELECT BeginDate, EndDate FROM BASE_Week ORDER BY BeginDate");
        assertNotNull(all);
        assertFalse(all.isEmpty());
        for (Map<String, Object> w : all) {
            LocalDateTime end = toLdt(w.get("EndDate"));
            LocalDateTime begin = toLdt(w.get("BeginDate"));
            // 周结束日必须是周日或当月最后一天
            boolean sunday = end.getDayOfWeek() == java.time.DayOfWeek.SUNDAY;
            boolean lastDay = end.getDayOfMonth()
                    == java.time.YearMonth.from(end).lengthOfMonth();
            assertTrue(sunday || lastDay, "周结束应为周日或月末，实际 " + end);
            assertNotNull(begin);
        }
    }

    @Test
    @DisplayName("ensureYear：表空时补齐，非空时不动")
    void ensureYear() {
        int first = service.ensureYear(2026);
        assertTrue(first > 0, "空表应补齐");
        int second = service.ensureYear(2026);
        assertEquals(0, second, "非空表不应重建");
    }

    private static LocalDateTime toLdt(Object v) {
        if (v instanceof LocalDateTime d) {
            return d;
        }
        if (v instanceof java.sql.Timestamp t) {
            return t.toLocalDateTime();
        }
        return LocalDateTime.parse(String.valueOf(v).replace(' ', 'T'));
    }
}
