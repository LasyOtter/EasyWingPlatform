package com.easywing.platform.scm.design.service;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.mapper.OrderNumMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 单号生成器（移植自原 `BLL.BASE.OrderNum.GetNewOrderNum`）
 * <p>
 * 原系统 {@code BASE_OrderNum} 只存「类别 + 年 + 月 + 日 + 当前序号」，
 * 单号本身由 类别字母 + 年份后两位 + 5 位左补零序号 拼成，例如样衣工单
 * {@code S19001441}（S=样衣工单，19=2019 年，001441=当年序号）。
 * <p>
 * 并发安全：取号在同一事务内以行锁（{@code SELECT ... FOR UPDATE}）读取并自增，
 * 避免两个请购同时拿到同一个序号。原系统靠数据库单点串行，这里用行锁等价替代。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class OrderNumGenerator {

    /** 单号类别 → 前缀字母（与原系统 Catagory 取值一致） */
    public static final String CAT_SAMPLE_ORDER = "S";

    private final OrderNumMapper orderNumMapper;

    public OrderNumGenerator(OrderNumMapper orderNumMapper) {
        this.orderNumMapper = orderNumMapper;
    }

    /**
     * 取下一个单号。
     *
     * @param catagory 类别前缀，如 {@link #CAT_SAMPLE_ORDER}
     * @return 形如 {@code S19001441} 的单号
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public String next(String catagory) {
        if (!StringUtils.hasText(catagory)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "单号类别必填");
        }
        LocalDate today = LocalDate.now();
        int year = today.getYear();

        // 行锁读取当年该类别的计数器
        List<Map<String, Object>> rows = orderNumMapper.selectForUpdate(catagory, year);
        LocalDateTime now = LocalDateTime.now();

        long index;
        if (rows.isEmpty()) {
            index = 1;
            orderNumMapper.insertCounter(
                    UUID.randomUUID().toString(),
                    catagory,
                    year,
                    today.getMonthValue(),
                    today.getDayOfMonth(),
                    index,
                    now);
        } else {
            Map<String, Object> r = rows.get(0);
            long cur = valueOf(r, "curIndex") instanceof Number n ? n.longValue() : 0L;
            index = cur + 1;
            Object id = valueOf(r, "id");
            orderNumMapper.updateCounter(String.valueOf(id), index, today.getMonthValue(), today.getDayOfMonth(), now);
        }
        // 年份取后两位 + 5 位左补零序号
        return catagory + String.format("%02d", year % 100) + String.format("%05d", index);
    }

    /** 大小写无关读取 Map 值（兼容驱动对列别名大小写的差异） */
    private static Object valueOf(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> en : row.entrySet()) {
            if (key.equalsIgnoreCase(en.getKey())) {
                return en.getValue();
            }
        }
        return null;
    }

    /**
     * 单号类别 → 前缀字母的映射，供调用方确认取值。
     */
    public static String prefixOf(String catagoryName) {
        return switch (catagoryName) {
            case "样衣工单" -> CAT_SAMPLE_ORDER;
            default -> throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "未知的单号类别: " + catagoryName);
        };
    }
}
