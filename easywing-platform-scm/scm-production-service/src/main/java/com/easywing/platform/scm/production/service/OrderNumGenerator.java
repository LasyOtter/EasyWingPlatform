package com.easywing.platform.scm.production.service;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.mapper.ProductionLookupMapper;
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
 * 单号由 类别字母 + 年份后两位 + 5 位左补零序号 拼成。
 * <p>
 * 并发安全：取号在独立事务内以行锁（{@code SELECT ... FOR UPDATE}）读取并自增。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class OrderNumGenerator {

    /** 延期申请（原 OrderNumCatagory.延期申请）；货期提前申请复用同一类别 */
    public static final String CAT_DELAY_APPLY = "Y";

    private final ProductionLookupMapper lookupMapper;

    public OrderNumGenerator(ProductionLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    /**
     * 取下一个单号，形如 {@code Y24000123}。
     *
     * @param catagory 类别前缀字母
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public String next(String catagory) {
        if (!StringUtils.hasText(catagory)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "单号类别必填");
        }
        LocalDate today = LocalDate.now();
        int year = today.getYear();

        List<Map<String, Object>> rows = lookupMapper.selectOrderNumForUpdate(catagory, year);

        long index;
        if (rows.isEmpty()) {
            index = 1;
            lookupMapper.insertOrderNum(
                    UUID.randomUUID().toString(),
                    catagory,
                    year,
                    today.getMonthValue(),
                    today.getDayOfMonth(),
                    index,
                    LocalDateTime.now());
        } else {
            Map<String, Object> r = rows.get(0);
            long cur = r.get("CurIndex") instanceof Number n ? n.longValue() : 0L;
            index = cur + 1;
            lookupMapper.updateOrderNum(
                    index,
                    today.getMonthValue(),
                    today.getDayOfMonth(),
                    LocalDateTime.now(),
                    String.valueOf(r.get("Id")));
        }
        return catagory + String.format("%02d", year % 100) + String.format("%05d", index);
    }
}
