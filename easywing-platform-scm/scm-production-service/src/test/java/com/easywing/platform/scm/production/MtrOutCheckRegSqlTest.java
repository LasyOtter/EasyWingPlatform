package com.easywing.platform.scm.production;

import com.easywing.platform.scm.production.mapper.MtrOutCheckRegMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 送检清单 SQL 可执行性测试（原系统 Reg_Data 移植）
 * <p>
 * 重点是**验证 SQL 在 MySQL 上语法正确、派生表与 JOIN 字段存在**——
 * 该 SQL 由 SQL Server 移植而来（CONCAT/COALESCE/LIMIT OFFSET），
 * 语法或字段错误只有在真实库执行时才暴露。
 * 数据量无关：只断言可执行且返回结构正确（空表也允许）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class MtrOutCheckRegSqlTest {

    @Autowired
    private MtrOutCheckRegMapper mapper;

    @Test
    @DisplayName("countReg：无过滤条件可执行")
    void countWithoutFilters() {
        long total = assertDoesNotThrow(() -> mapper.countReg(null, null, null, false));
        assertTrue(total >= 0);
    }

    @Test
    @DisplayName("countReg：onlyUnchecked + 日期 + 关键字 组合可执行")
    void countWithFilters() {
        assertDoesNotThrow(() -> mapper.countReg("2024-01-01", "2030-01-01", "PO", true));
    }

    @Test
    @DisplayName("selectRegList：可执行并返回列表（含分页参数）")
    void selectList() {
        List<Map<String, Object>> rows =
                assertDoesNotThrow(() -> mapper.selectRegList(null, null, null, false, 20, 0));
        assertNotNull(rows);
    }

    @Test
    @DisplayName("selectRegList：带过滤条件可执行")
    void selectListWithFilters() {
        assertDoesNotThrow(() -> mapper.selectRegList("2024-01-01", "2030-01-01", "PO", true, 10, 0));
    }

    private static void assertTrue(boolean b) {
        org.junit.jupiter.api.Assertions.assertTrue(b);
    }
}
