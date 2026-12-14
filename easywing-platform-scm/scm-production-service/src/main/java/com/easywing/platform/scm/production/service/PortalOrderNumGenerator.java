package com.easywing.platform.scm.production.service;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 单号生成器（移植自原 {@code BLL.BASE.OrderNum.GetNewOrderNum}）
 * <p>
 * 原系统 {@code BASE_OrderNum} 存「类别 + 年 + 月 + 日 + 当前序号」，
 * 单号 = 类别字母 + 年份后两位 + 5 位左补零序号。
 * <p>
 * 并发安全：取号在独立事务内以行锁（{@code SELECT ... FOR UPDATE}）读取并自增。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class PortalOrderNumGenerator {

    /** 成衣预约入库（原 OrderNumCatagory.成衣预约 = "C"） */
    public static final String CAT_RESERVE_STORAGE = "C";
    /** 物料领用（原 OrderNumCatagory.物料领用 = "H"） */
    public static final String CAT_TAKE_MTR = "H";

    /** 余料入库（原 OrderNumCatagory.余料入库 = "W"） */
    public static final String CAT_ODD_MTR_IN = "W";

    private final JdbcTemplate jdbcTemplate;

    public PortalOrderNumGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 取下一个单号，形如 {@code R24000123}。
     */
    @org.springframework.transaction.annotation.Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW,
            rollbackFor = Exception.class)
    public String next(String catagory) {
        if (!StringUtils.hasText(catagory)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "单号类别必填");
        }
        LocalDate today = LocalDate.now();
        int year = today.getYear();

        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT Id, CurIndex FROM BASE_OrderNum
                WHERE Catagory = ? AND OrderYear = ?
                ORDER BY CurIndex DESC LIMIT 1
                FOR UPDATE
                """, catagory, year);

        long index;
        if (rows.isEmpty()) {
            index = 1;
            jdbcTemplate.update("""
                    INSERT INTO BASE_OrderNum (Id, Catagory, OrderYear, OrderMonth, OrderDay, CurIndex, CreateDate)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """, java.util.UUID.randomUUID().toString(), catagory, year,
                    today.getMonthValue(), today.getDayOfMonth(), index, java.time.LocalDateTime.now());
        } else {
            Map<String, Object> r = rows.get(0);
            long cur = r.get("CurIndex") instanceof Number n ? n.longValue() : 0L;
            index = cur + 1;
            jdbcTemplate.update("""
                    UPDATE BASE_OrderNum
                    SET CurIndex = ?, OrderMonth = ?, OrderDay = ?, ModifyDate = ?
                    WHERE Id = ?
                    """, index, today.getMonthValue(), today.getDayOfMonth(),
                    java.time.LocalDateTime.now(), r.get("Id"));
        }
        return catagory + String.format("%02d", year % 100) + String.format("%05d", index);
    }
}
