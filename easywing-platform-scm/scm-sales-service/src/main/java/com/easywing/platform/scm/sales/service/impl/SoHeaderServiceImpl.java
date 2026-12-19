package com.easywing.platform.scm.sales.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.Customer;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.entity.SoLine;
import com.easywing.platform.scm.sales.mapper.CustomerMapper;
import com.easywing.platform.scm.sales.mapper.SoHeaderMapper;
import com.easywing.platform.scm.sales.service.SoHeaderService;
import com.easywing.platform.scm.sales.service.SoLineService;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 销售订单 服务实现（Task 71）
 * <p>
 * 状态机存 OrderStatus 字段：
 * DRAFT -> PENDING -> APPROVED -> ALLOCATED -> SHIPPED -> SIGNED -> COMPLETED，
 * DRAFT/PENDING/APPROVED 可取消；仅草稿可编辑/删除；
 * 订单号自动生成（SO+日期+随机流水），提交校验明细与客户信用额度。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SoHeaderServiceImpl extends ServiceImpl<SoHeaderMapper, SoHeader> implements SoHeaderService {

    /** 配货中 */
    private static final String ALLOCATED = "ALLOCATED";
    /** 已发货 */
    private static final String SHIPPED = "SHIPPED";
    /** 已签收 */
    private static final String SIGNED = "SIGNED";

    private static final DateTimeFormatter NUM_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final SoLineService lineService;
    private final CustomerMapper customerMapper;

    public SoHeaderServiceImpl(SoLineService lineService, CustomerMapper customerMapper) {
        this.lineService = lineService;
        this.customerMapper = customerMapper;
    }

    @Override
    public boolean save(SoHeader entity) {
        validateCustomer(entity.getCustomerId());
        if (!StringUtils.hasText(entity.getOrderNum())) {
            entity.setOrderNum(nextOrderNum());
        } else {
            validateOrderNumUnique(entity.getOrderNum());
        }
        if (entity.getOrderDate() == null) {
            entity.setOrderDate(LocalDateTime.now());
        }
        validateDeliveryDate(entity);
        if (!StringUtils.hasText(entity.getOrderStatus())) {
            entity.setOrderStatus(DRAFT);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(SoHeader entity) {
        SoHeader old = getOrThrow(entity.getHeadId());
        if (!DRAFT.equals(old.getOrderStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "非草稿订单不可编辑，请走状态流转");
        }
        // 订单号系统生成，不可编辑
        entity.setOrderNum(old.getOrderNum());
        validateDeliveryDate(entity);
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        SoHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + id);
        }
        if (!DRAFT.equals(old.getOrderStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅草稿订单可删除");
        }
        // 级联删除明细行
        lineService.remove(
                lineService.lambdaQuery().eq(SoLine::getHeadId, old.getHeadId()).getWrapper());
        return super.removeById(id);
    }

    @Override
    public void submit(String id) {
        SoHeader e = getOrThrow(id);
        requireStatus(e, DRAFT, "仅草稿(DRAFT)状态可提交");
        List<SoLine> lines = lineService.lambdaQuery().eq(SoLine::getHeadId, id).list();
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "订单无明细行，不可提交");
        }
        for (SoLine line : lines) {
            if (line.getQty() == null
                    || line.getQty() <= 0
                    || line.getUnitPrice() == null
                    || line.getUnitPrice() <= 0) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "明细数量/单价必须为正数: " + line.getItemSkcId());
            }
        }
        validateDeliveryDate(e);
        validateCredit(e);
        // 审批联动：本地状态机提交为 PENDING；SYS_FlowConfig 可经 SystemWorkflowClient 按流程编码映射后推进
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, PENDING)
                .update();
    }

    @Override
    public void approve(String id) {
        SoHeader e = getOrThrow(id);
        requireStatus(e, PENDING, "仅待审核(PENDING)状态可审核");
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, APPROVED)
                .update();
    }

    @Override
    public void reject(String id, String opinion) {
        if (!StringUtils.hasText(opinion)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回意见必填");
        }
        SoHeader e = getOrThrow(id);
        requireStatus(e, PENDING, "仅待审核(PENDING)状态可驳回");
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, DRAFT)
                .set(SoHeader::getAtt5, opinion)
                .update();
    }

    @Override
    public void allocate(String id) {
        SoHeader e = getOrThrow(id);
        requireStatus(e, APPROVED, "仅已审核(APPROVED)状态可配货");
        // 配货联动：库存服务暂无配货任务端点，待配货模型落地后接线
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, ALLOCATED)
                .update();
    }

    @Override
    public void ship(String id) {
        SoHeader e = getOrThrow(id);
        requireStatus(e, ALLOCATED, "仅配货(ALLOCATED)状态可发货");
        // 送货联动：生产服务送货单端点 /api/v1/deliveries 已就绪，可经 ProductionDeliveryClient 扩展创建后接线
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, SHIPPED)
                .update();
    }

    @Override
    public void sign(String id) {
        SoHeader e = getOrThrow(id);
        requireStatus(e, SHIPPED, "仅发货(SHIPPED)状态可签收");
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, SIGNED)
                .set(SoHeader::getSignDate, LocalDateTime.now())
                .update();
    }

    @Override
    public void complete(String id) {
        SoHeader e = getOrThrow(id);
        requireStatus(e, SIGNED, "仅签收(SIGNED)状态可完成");
        // 结算联动：财务服务 /api/v1/settlement/returns 已就绪，待结算单模型对齐后接线
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, COMPLETED)
                .set(SoHeader::getCompleteDate, LocalDateTime.now())
                .update();
    }

    @Override
    public void cancel(String id) {
        SoHeader e = getOrThrow(id);
        if (!DRAFT.equals(e.getOrderStatus())
                && !PENDING.equals(e.getOrderStatus())
                && !APPROVED.equals(e.getOrderStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅草稿/待审核/已审核状态可取消");
        }
        lambdaUpdate()
                .eq(SoHeader::getHeadId, id)
                .set(SoHeader::getOrderStatus, CANCELLED)
                .update();
    }

    /** 校验客户存在且启用 */
    private void validateCustomer(String customerId) {
        if (!StringUtils.hasText(customerId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "客户(CustomerId)必填");
        }
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "客户不存在: " + customerId);
        }
        if (customer.getIsEnabled() != null && !customer.getIsEnabled()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "客户已停用，不可新建订单");
        }
    }

    private void validateDeliveryDate(SoHeader e) {
        if (e.getDeliveryDate() != null
                && e.getOrderDate() != null
                && e.getDeliveryDate().isBefore(e.getOrderDate())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "交期不得早于订单日期");
        }
    }

    private void validateOrderNumUnique(String orderNum) {
        boolean exists = lambdaQuery().eq(SoHeader::getOrderNum, orderNum).exists();
        if (exists) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "订单号已存在: " + orderNum);
        }
    }

    /** 信用额度校验：该客户未取消订单累计金额 + 本单金额不得超过信用额度 */
    private void validateCredit(SoHeader e) {
        Customer customer = customerMapper.selectById(e.getCustomerId());
        if (customer == null || customer.getCreditLimit() == null) {
            return;
        }
        double accumulated = lambdaQuery()
                .eq(SoHeader::getCustomerId, e.getCustomerId())
                .ne(SoHeader::getOrderStatus, CANCELLED)
                .ne(SoHeader::getHeadId, e.getHeadId())
                .list()
                .stream()
                .mapToDouble(h -> h.getTotalAmount() == null ? 0 : h.getTotalAmount())
                .sum();
        double current = e.getTotalAmount() == null ? 0 : e.getTotalAmount();
        if (accumulated + current > customer.getCreditLimit()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "超出客户信用额度: " + customer.getCreditLimit());
        }
    }

    private void requireStatus(SoHeader e, String expect, String message) {
        if (!expect.equals(e.getOrderStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, message);
        }
    }

    /** 订单号规则：SO + yyyyMMddHHmmssSSS + 2位随机数 */
    private String nextOrderNum() {
        return "SO" + LocalDateTime.now().format(NUM_FMT)
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100));
    }

    private SoHeader getOrThrow(String id) {
        SoHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + id);
        }
        return e;
    }
}
