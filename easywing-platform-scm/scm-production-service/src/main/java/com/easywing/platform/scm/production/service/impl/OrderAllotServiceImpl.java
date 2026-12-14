package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.OrderAllot;
import com.easywing.platform.scm.production.mapper.OrderAllotMapper;
import com.easywing.platform.scm.production.service.OrderAllotService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 供应商订单分配 服务实现
 * <p>
 * 覆盖 save，植入订单号/供应商必填与供应商确认状态机。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OrderAllotServiceImpl extends ServiceImpl<OrderAllotMapper, OrderAllot> implements OrderAllotService {

    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public OrderAllotServiceImpl(org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean save(OrderAllot entity) {
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "订单号(OrderNum)必填");
        }
        if (!StringUtils.hasText(entity.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商(VdId)必填");
        }
        // 原 OrderAllot._Add：制单号必须存在，且已完成（OrderStatus=2/3）不可再分配
        // 用 queryForList 取值，避免 queryForObject 无结果时抛 EmptyResultDataAccessException
        java.util.List<Integer> statuses = jdbcTemplate.queryForList(
                "SELECT OrderStatus FROM PO_ProductHeader WHERE OrderNum = ? ORDER BY CreateDate DESC LIMIT 1",
                Integer.class, entity.getOrderNum());
        Integer status = statuses.isEmpty() ? null : statuses.get(0);
        if (status == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND,
                    String.format("找不到制单号【%s】！", entity.getOrderNum()));
        }
        if (status != null && status != 1) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                    String.format("制单号【%s】已完成，无法操作！", entity.getOrderNum()));
        }
        return super.save(entity);
    }

    @Override
    public void vdConfirm(String id, String confirmUser) {
        OrderAllot e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "分配单不存在: " + id);
        }
        if (Boolean.TRUE.equals(e.getIsVdConfirm())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "已确认，无须重复操作");
        }
        // 原系统：分配单未终审不可确认（IsAuditEnd 语义）
        Integer audit = jdbcTemplate.queryForObject(
                "SELECT AuditStatus FROM PDC_OrderAllot WHERE Id = ?", Integer.class, id);
        if (audit == null || audit != 3) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前审核状态无法操作");
        }
        if (!Boolean.TRUE.equals(e.getIsVdConfirmFirst())) {
            e.setIsVdConfirmFirst(Boolean.TRUE);
            e.setVdConfirmUserFirst(confirmUser);
            e.setVdConfirmDateFirst(LocalDateTime.now());
        }
        e.setIsVdConfirm(Boolean.TRUE);
        e.setVdConfirmUser(confirmUser);
        e.setVdConfirmDate(LocalDateTime.now());
        super.updateById(e);
    }

    @Override
    public void printFlag(String id, String printUser) {
        OrderAllot e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "分配单不存在: " + id);
        }
        if (Boolean.TRUE.equals(e.getIsPrintFlag())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "分配单已打印");
        }
        e.setIsPrintFlag(Boolean.TRUE);
        e.setPrintFlagUser(printUser);
        e.setPrintFlagDate(LocalDateTime.now());
        super.updateById(e);
    }

    @Override
    public void vdUnconfirm(String id) {
        OrderAllot e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "分配单不存在: " + id);
        }
        if (!Boolean.TRUE.equals(e.getIsVdConfirm())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "未确认，无须取消");
        }
        // 原系统：仅制单处于「生产中」(OrderStatus=1) 才允许取消
        Integer st = jdbcTemplate.queryForObject(
                "SELECT OrderStatus FROM PO_ProductHeader WHERE OrderNum = ?", Integer.class, e.getOrderNum());
        if (st == null || st != 1) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前订单状态无法取消");
        }
        e.setIsVdConfirm(Boolean.FALSE);
        e.setVdConfirmUser(null);
        e.setVdConfirmDate(null);
        // 用 LambdaUpdate 显式置 null（updateById 会跳过 null 字段）
        lambdaUpdate().eq(OrderAllot::getId, id)
                .set(OrderAllot::getIsVdConfirm, Boolean.FALSE)
                .set(OrderAllot::getVdConfirmUser, null)
                .set(OrderAllot::getVdConfirmDate, null)
                .update();
    }
}
