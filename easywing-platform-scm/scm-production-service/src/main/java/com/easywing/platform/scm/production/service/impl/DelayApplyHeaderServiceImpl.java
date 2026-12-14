package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;
import com.easywing.platform.scm.production.mapper.DelayApplyHeaderMapper;
import com.easywing.platform.scm.production.service.DelayApplyHeaderService;
import com.easywing.platform.scm.production.service.OrderNumGenerator;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 延期申请单 / 货期提前申请 服务实现
 * <p>
 * 移植自原 {@code PDC/DelayApplyController} 与 {@code PDC/EarlyDeliveryController}：
 * 两类申请**共用 PDC_DelayApply 表**，以 {@code Category} 区分
 * （「延期申请」/「提前申请」），原系统「提前申请」的新增逻辑就在
 * EarlyDelivery 控制器里，直接用同一张表。
 * <p>
 * 原系统规则：
 * <ol>
 *   <li>**单号自动生成**（原 {@code OrderNum.GetNewOrderNum(延期申请)}），非前端传入</li>
 *   <li>关联制单号必须在生产订单分配中已存在（原「当前制单号不存在，请您确认后再填写！」）</li>
 *   <li>制单已完成（OrderStatus=2）时不可再申请（原「已是完成状态，不能再做延期申请操作！」）</li>
 *   <li>提前申请的前置条件：该采购行必须已有延期申请（原 {@code Check_Add}）</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DelayApplyHeaderServiceImpl
        extends ServiceImpl<DelayApplyHeaderMapper, DelayApplyHeader>
        implements DelayApplyHeaderService {

    /** 申请类别：延期申请 */
    public static final String CAT_DELAY = "延期申请";
    /** 申请类别：提前申请（原 EarlyDelivery 使用） */
    public static final String CAT_EARLY = "提前申请";

    /** 制单状态：已完成 */
    private static final int ORDER_STATUS_DONE = 2;

    private final OrderNumGenerator orderNumGenerator;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public DelayApplyHeaderServiceImpl(OrderNumGenerator orderNumGenerator,
                                       org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.orderNumGenerator = orderNumGenerator;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== 校验 ====================

    /**
     * 关联制单号校验（原 EarlyDelivery `_Add` 中的两段检查）：
     * 必须存在于生产订单分配，且制单未完成。
     */
    private void validateRelatedOrder(String relOrderNum) {
        if (!StringUtils.hasText(relOrderNum)) {
            return;
        }
        String no = relOrderNum.trim();
        Integer allot = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PDC_OrderAllot WHERE OrderNum = ?", Integer.class, no);
        if (allot == null || allot == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    "当前制单号不存在，请您确认后再填写！");
        }
        List<Map<String, Object>> head = jdbcTemplate.queryForList(
                "SELECT OrderStatus FROM PO_ProductHeader WHERE OrderNum = ?", no);
        if (!head.isEmpty()) {
            Object st = valueOf(head.get(0), "OrderStatus");
            if (st instanceof Number n && n.intValue() == ORDER_STATUS_DONE) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                        String.format("您好，制单号为【%s】已是完成状态，不能再做延期申请操作！", no));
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
    public boolean save(DelayApplyHeader entity) {
        if (!StringUtils.hasText(entity.getCategory())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "延期类型(Category)必填");
        }
        if (!StringUtils.hasText(entity.getDutyUser())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "责任人(DutyUser)必填");
        }
        // 单号：原系统自动生成；显式传入时做唯一校验
        if (!StringUtils.hasText(entity.getOrderNum())) {
            entity.setOrderNum(orderNumGenerator.next(OrderNumGenerator.CAT_DELAY_APPLY));
        } else if (lambdaQuery().eq(DelayApplyHeader::getOrderNum, entity.getOrderNum()).exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "延期单号已存在: " + entity.getOrderNum());
        }
        if (StringUtils.hasText(entity.getRelOrderNum())) {
            entity.setRelOrderNum(entity.getRelOrderNum().trim());
        }
        validateRelatedOrder(entity.getRelOrderNum());
        // 原系统新增申请时审核状态置 0（未开始）
        if (entity.getAuditStatus() == null) {
            entity.setAuditStatus(0);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(DelayApplyHeader entity) {
        if (StringUtils.hasText(entity.getOrderNum())) {
            boolean dup = lambdaQuery()
                    .eq(DelayApplyHeader::getOrderNum, entity.getOrderNum())
                    .ne(DelayApplyHeader::getHeadId, entity.getHeadId()).exists();
            if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "延期单号已存在: " + entity.getOrderNum());
        }
        return super.updateById(entity);
    }

    // ==================== 货期提前申请的前置校验 ====================

    /**
     * 提前申请前置校验（原 {@code PDC/EarlyDelivery/Check_Add}）：
     * 该采购行必须已有延期申请记录，否则不允许申请提前。
     */
    @Override
    public boolean canApplyEarly(String poProductLineId) {
        if (!StringUtils.hasText(poProductLineId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "采购行(PoProductLineId)必填");
        }
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM PDC_DelayApplyLine WHERE PoProductLineId = ?",
                Integer.class, poProductLineId);
        return n != null && n > 0;
    }
}
