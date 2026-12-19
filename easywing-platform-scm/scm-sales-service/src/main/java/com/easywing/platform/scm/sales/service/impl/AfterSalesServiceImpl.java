package com.easywing.platform.scm.sales.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.AfterSales;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.mapper.AfterSalesMapper;
import com.easywing.platform.scm.sales.mapper.SoHeaderMapper;
import com.easywing.platform.scm.sales.service.AfterSalesService;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 售后工单 服务实现（扩展需求 4）
 * <p>
 * 仅签收/完成订单可创建工单；工单号自动生成（AS+日期+随机流水）唯一；
 * 状态存 Status 字段：PENDING(待受理) -> PROCESSING(处理中) -> CLOSED(已关闭)；
 * 关闭需责任方+结论，关闭后工单仅可查看。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AfterSalesServiceImpl extends ServiceImpl<AfterSalesMapper, AfterSales> implements AfterSalesService {

    /** 已签收（订单状态，创建工单的前置条件） */
    private static final String SIGNED = "SIGNED";
    /** 处理中 */
    private static final String PROCESSING = "PROCESSING";
    /** 已关闭 */
    private static final String CLOSED = "CLOSED";

    private static final DateTimeFormatter NUM_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final SoHeaderMapper soHeaderMapper;

    public AfterSalesServiceImpl(SoHeaderMapper soHeaderMapper) {
        this.soHeaderMapper = soHeaderMapper;
    }

    @Override
    public boolean save(AfterSales entity) {
        if (!StringUtils.hasText(entity.getOrderId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联销售订单(OrderId)必填");
        }
        SoHeader order = soHeaderMapper.selectById(entity.getOrderId());
        if (order == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + entity.getOrderId());
        }
        if (!SIGNED.equals(order.getOrderStatus()) && !COMPLETED.equals(order.getOrderStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅签收(SIGNED)/完成(COMPLETED)订单可创建售后工单");
        }
        if (!StringUtils.hasText(entity.getExceptionType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "异常类型(ExceptionType)必填");
        }
        if (!StringUtils.hasText(entity.getAfterSalesNum())) {
            entity.setAfterSalesNum(nextAfterSalesNum());
        } else if (lambdaQuery()
                .eq(AfterSales::getAfterSalesNum, entity.getAfterSalesNum())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "工单号已存在: " + entity.getAfterSalesNum());
        }
        if (!StringUtils.hasText(entity.getStatus())) {
            entity.setStatus(PENDING);
        }
        if (entity.getApplyDate() == null) {
            entity.setApplyDate(LocalDateTime.now());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(AfterSales entity) {
        AfterSales old = getById(entity.getId());
        if (old != null && CLOSED.equals(old.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已关闭工单不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        AfterSales old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "售后工单不存在: " + id);
        }
        if (CLOSED.equals(old.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已关闭工单不可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void accept(String id) {
        AfterSales e = getOrThrow(id);
        if (!PENDING.equals(e.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待受理(PENDING)状态可受理");
        }
        lambdaUpdate()
                .eq(AfterSales::getId, id)
                .set(AfterSales::getStatus, PROCESSING)
                .update();
    }

    @Override
    public void close(String id, String responsibleParty, String conclusion) {
        if (!StringUtils.hasText(responsibleParty)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "责任方(ResponsibleParty)必填");
        }
        if (!StringUtils.hasText(conclusion)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "处理结论(Conclusion)必填");
        }
        AfterSales e = getOrThrow(id);
        if (!PROCESSING.equals(e.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅处理中(PROCESSING)状态可关闭");
        }
        lambdaUpdate()
                .eq(AfterSales::getId, id)
                .set(AfterSales::getStatus, CLOSED)
                .set(AfterSales::getResponsibleParty, responsibleParty)
                .set(AfterSales::getConclusion, conclusion)
                .set(AfterSales::getCloseDate, LocalDateTime.now())
                .update();
    }

    /** 工单号规则：AS + yyyyMMddHHmmssSSS + 2位随机数 */
    private String nextAfterSalesNum() {
        return "AS" + LocalDateTime.now().format(NUM_FMT)
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100));
    }

    private AfterSales getOrThrow(String id) {
        AfterSales e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "售后工单不存在: " + id);
        }
        return e;
    }
}
