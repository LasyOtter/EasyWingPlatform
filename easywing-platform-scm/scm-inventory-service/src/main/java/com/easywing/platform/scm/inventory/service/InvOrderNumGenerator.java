package com.easywing.platform.scm.inventory.service;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.mapper.InventoryLookupMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 库存域单号生成器（移植原 {@code BLL.BASE.OrderNum.GetNewOrderNum}）。
 * <p>原系统 {@code BASE_OrderNum} 按「类别 + 年」累计序号，单号 = 类别字母 + 年份后两位 + 5 位左补零。
 * 取号在独立事务内以行锁读取并自增，避免并发重号。
 */
@Component
public class InvOrderNumGenerator {

    /** 物料领用（原 OrderNumCatagory.物料领用 = "H"） */
    public static final String CAT_TAKE_MTR = "H";
    /** 物料出库（原 OrderNumCatagory.物料出库 = "K"） */
    public static final String CAT_TAKE_MTR_OUT = "K";

    private final InventoryLookupMapper lookupMapper;

    public InvOrderNumGenerator(InventoryLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    @org.springframework.transaction.annotation.Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW,
            rollbackFor = Exception.class)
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
            Object rawCur = r.containsKey("CurIndex") ? r.get("CurIndex") : r.get("curindex");
            long cur = rawCur instanceof Number n ? n.longValue() : 0L;
            Object rawId = r.containsKey("Id") ? r.get("Id") : r.get("id");
            index = cur + 1;
            lookupMapper.updateOrderNum(
                    index, today.getMonthValue(), today.getDayOfMonth(), LocalDateTime.now(), String.valueOf(rawId));
        }
        return catagory + String.format("%02d", year % 100) + String.format("%05d", index);
    }
}
