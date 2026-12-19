package com.easywing.platform.scm.sales.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.client.ProductionDeliveryClient;
import com.easywing.platform.scm.sales.entity.Logistics;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.mapper.LogisticsMapper;
import com.easywing.platform.scm.sales.mapper.SoHeaderMapper;
import com.easywing.platform.scm.sales.service.LogisticsService;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 物流单 服务实现（扩展需求 3）
 * <p>
 * 创建时订单必须处于已发货(SHIPPED)状态；承运商必填；
 * 物流单号自动生成（L+日期+随机流水）唯一；
 * 状态存 Status 字段：PENDING -> IN_TRANSIT -> SIGNED（签收由轨迹联动），可标记 ABNORMAL。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class LogisticsServiceImpl extends ServiceImpl<LogisticsMapper, Logistics> implements LogisticsService {

    /** 已发货（订单状态，创建物流单的前置条件） */
    private static final String SHIPPED = "SHIPPED";
    /** 运输中 */
    private static final String IN_TRANSIT = "IN_TRANSIT";
    /** 已签收 */
    public static final String SIGNED = "SIGNED";
    /** 异常 */
    private static final String ABNORMAL = "ABNORMAL";

    private static final DateTimeFormatter NUM_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final SoHeaderMapper soHeaderMapper;
    private final ProductionDeliveryClient deliveryClient;

    public LogisticsServiceImpl(SoHeaderMapper soHeaderMapper, ProductionDeliveryClient deliveryClient) {
        this.soHeaderMapper = soHeaderMapper;
        this.deliveryClient = deliveryClient;
    }

    @Override
    public boolean save(Logistics entity) {
        if (!StringUtils.hasText(entity.getOrderId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联销售订单(OrderId)必填");
        }
        SoHeader order = soHeaderMapper.selectById(entity.getOrderId());
        if (order == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单不存在: " + entity.getOrderId());
        }
        if (!SHIPPED.equals(order.getOrderStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已发货(SHIPPED)订单可创建物流单");
        }
        if (!StringUtils.hasText(entity.getCarrier())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "承运商(Carrier)必填");
        }
        if (!StringUtils.hasText(entity.getLogisticsNum())) {
            entity.setLogisticsNum(nextLogisticsNum());
        } else if (lambdaQuery()
                .eq(Logistics::getLogisticsNum, entity.getLogisticsNum())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "物流单号已存在: " + entity.getLogisticsNum());
        }
        // 校验送货单(PDC_TakeDelivery)有效（Feign 生产服务 /api/v1/deliveries/{id}）
        if (StringUtils.hasText(entity.getDeliveryId())) {
            var remote = deliveryClient.detail(entity.getDeliveryId());
            if (!remote.isSuccess()) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "送货单无效: " + remote.getMessage());
            }
        }
        if (!StringUtils.hasText(entity.getStatus())) {
            entity.setStatus(PENDING);
        }
        if (entity.getShipDate() == null) {
            entity.setShipDate(LocalDateTime.now());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Logistics entity) {
        Logistics old = getById(entity.getId());
        if (old != null && SIGNED.equals(old.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已签收物流单不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        Logistics old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物流单不存在: " + id);
        }
        if (SIGNED.equals(old.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已签收物流单不可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void ship(String id) {
        Logistics e = getOrThrow(id);
        if (!PENDING.equals(e.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待发货(PENDING)状态可交承运商");
        }
        lambdaUpdate()
                .eq(Logistics::getId, id)
                .set(Logistics::getStatus, IN_TRANSIT)
                .update();
    }

    @Override
    public void abnormal(String id) {
        Logistics e = getOrThrow(id);
        if (SIGNED.equals(e.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "已签收物流单不可标记异常");
        }
        lambdaUpdate()
                .eq(Logistics::getId, id)
                .set(Logistics::getStatus, ABNORMAL)
                .update();
    }

    /** 物流单号规则：L + yyyyMMddHHmmssSSS + 2位随机数 */
    private String nextLogisticsNum() {
        return "L" + LocalDateTime.now().format(NUM_FMT)
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100));
    }

    private Logistics getOrThrow(String id) {
        Logistics e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "物流单不存在: " + id);
        }
        return e;
    }
}
