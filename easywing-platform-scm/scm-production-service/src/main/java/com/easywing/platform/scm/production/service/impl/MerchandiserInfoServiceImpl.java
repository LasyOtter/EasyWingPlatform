package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.MerchandiserInfo;
import com.easywing.platform.scm.production.mapper.MerchandiserInfoMapper;
import com.easywing.platform.scm.production.service.MerchandiserInfoService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 生产跟单 服务实现（移植自原 {@code PDC/MerchandiserController}）
 * <p>
 * 原系统两条真实规则：
 * <ol>
 *   <li>**面料实际到厂日期不得早于大货下单日期**——
 *       原 `_Edit` 比较 {@code MtrActualReadyDate} 与采购单头的 {@code CreateDate}，
 *       早于则报「面料实际到厂日期不能小于大货下单日期，请检查！」</li>
 *   <li>**每行（PoProductLineId）只能有一条跟单记录**——
 *       原 `_Edit` 在插入前查 repetitionoldModel，命中则提示「数据已更新，请刷新页面」</li>
 * </ol>
 * 另含 {@code setMerchandiser}：按采购行反查生产订单分配（PDC_OrderAllot）并改跟单员。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MerchandiserInfoServiceImpl
        extends ServiceImpl<MerchandiserInfoMapper, MerchandiserInfo>
        implements MerchandiserInfoService {

    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public MerchandiserInfoServiceImpl(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== 校验 ====================

    /**
     * 面料实际到厂日期不得早于大货下单日期
     * （原 `_Edit`：MtrActualReadyDate < PO_ProductHeader.CreateDate 则拒绝）。
     */
    private void validateReadyDate(MerchandiserInfo e) {
        if (e.getMtrActualReadyDate() == null || !StringUtils.hasText(e.getPoProductLineId())) {
            return;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT h.CreateDate AS orderDate, h.OrderNum AS orderNum
                FROM PO_ProductLine pl
                JOIN PO_ProductHeader h ON h.HeadId = pl.HeadId
                WHERE pl.LineId = ?
                """, e.getPoProductLineId());
        if (rows.isEmpty()) {
            // 找不到采购行时由调用方决定：不阻断（原系统也仅提示找不到数据）
            return;
        }
        // 注意：SQL 中列别名为 orderDate，键名须与别名一致（大小写无关查找）
        java.time.LocalDate orderDay = toLocalDate(valueOf(rows.get(0), "orderDate"));
        if (orderDay != null && e.getMtrActualReadyDate().toLocalDate().isBefore(orderDay)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                    "面料实际到厂日期不能小于大货下单日期，请检查！");
        }
    }

    /**
     * 把 JDBC 可能返回的 {@code LocalDateTime} / {@code Timestamp} / {@code LocalDate}
     * / 字符串统一转成本地日期，避免依赖具体驱动类型。
     */
    private static java.time.LocalDate toLocalDate(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof java.time.LocalDateTime ldt) {
            return ldt.toLocalDate();
        }
        if (v instanceof java.time.LocalDate ld) {
            return ld;
        }
        if (v instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime().toLocalDate();
        }
        if (v instanceof java.util.Date d) {
            return d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }
        String s = String.valueOf(v).trim();
        if (s.length() >= 10) {
            try {
                return java.time.LocalDate.parse(s.substring(0, 10));
            } catch (RuntimeException ignore) {
                return null;
            }
        }
        return null;
    }

    /**
     * 每行唯一（原 `_Edit` 的 repetitionoldModel 查询）。
     * <p>原系统提示「数据已更新，请刷新页面」，语义是并发下同一行已有记录。
     */
    private void validateUniqueLine(MerchandiserInfo e, String selfId) {
        if (!StringUtils.hasText(e.getPoProductLineId())) {
            return;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT Id FROM PDC_MerchandiserInfo WHERE PoProductLineId = ?", e.getPoProductLineId());
        for (Map<String, Object> r : rows) {
            Object id = valueOf(r, "Id");
            if (selfId == null || !selfId.equals(String.valueOf(id))) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        "您好，数据已更新，请刷新页面");
            }
        }
    }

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

    // ==================== 覆盖 CRUD ====================

    @Override
    public boolean save(MerchandiserInfo entity) {
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoItemSkcId必填");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        validateUniqueLine(entity, null);
        validateReadyDate(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(MerchandiserInfo entity) {
        MerchandiserInfo old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到大货采购数据");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            entity.setPoProductLineId(old.getPoProductLineId());
        }
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            entity.setPoItemSkcId(old.getPoItemSkcId());
        }
        validateUniqueLine(entity, old.getId());
        validateReadyDate(entity);
        return super.updateById(entity);
    }

    // ==================== 跟单员设置 ====================

    /**
     * 修改跟单员（原 {@code PDC/Merchandiser/setMerchandiser}）。
     * <p>原流程：采购行 → 采购单头 → 按 OrderNum 找生产订单分配 → 改 Merchandiser。
     * 三步任一缺失都有明确的错误提示。
     */
    @Override
    public String setMerchandiser(String poProductLineId, String merchandiser) {
        if (!StringUtils.hasText(poProductLineId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "采购行(PoProductLineId)必填");
        }
        if (!StringUtils.hasText(merchandiser)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "跟单员(Merchandiser)必填");
        }
        List<Map<String, Object>> line = jdbcTemplate.queryForList("""
                SELECT pl.LineId AS lineId, h.HeadId AS headId, h.OrderNum AS orderNum
                FROM PO_ProductLine pl
                LEFT JOIN PO_ProductHeader h ON h.HeadId = pl.HeadId
                WHERE pl.LineId = ?
                """, poProductLineId);
        if (line.isEmpty()) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未新增数据");
        }
        Object orderNum = valueOf(line.get(0), "OrderNum");
        if (orderNum == null || !StringUtils.hasText(String.valueOf(orderNum))) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未找到大货采购数据");
        }
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PDC_OrderAllot WHERE OrderNum = ?", Integer.class, orderNum);
        if (n == null || n == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    String.format("找不到生产订单分配【制单号-%s】数据", orderNum));
        }
        jdbcTemplate.update("UPDATE PDC_OrderAllot SET Merchandiser = ?, ModifyDate = ? WHERE OrderNum = ?",
                merchandiser, java.time.LocalDateTime.now(), orderNum);
        return merchandiser;
    }
}
