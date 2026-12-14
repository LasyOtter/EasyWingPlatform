package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.constant.ScmStatus;
import com.easywing.platform.scm.purchase.entity.MaterielHeader;
import com.easywing.platform.scm.purchase.mapper.MaterielHeaderMapper;
import com.easywing.platform.scm.purchase.service.MaterielHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;

/**
 * 物料采购订单 服务实现
 * <p>
 * 覆盖 CRUD，植入订单号唯一、供应商/设计必填与订单状态机（草稿→已确认→已完成/已关闭）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MaterielHeaderServiceImpl extends ServiceImpl<MaterielHeaderMapper, MaterielHeader>
        implements MaterielHeaderService {

    /** 已确认 */
    private static final String CONFIRMED = "CONFIRMED";

    private void validateRequired(MaterielHeader e) {
        if (!StringUtils.hasText(e.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商(VdId)必填");
        }
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DsId)必填");
        }
    }

    /** 订单号唯一（排除自身） */
    private void validateOrderNum(MaterielHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<MaterielHeader> q = new LambdaQueryWrapper<>();
        q.eq(MaterielHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(MaterielHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "订单号已存在: " + e.getOrderNum());
        }
    }

    @Override
    public boolean save(MaterielHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        if (!StringUtils.hasText(entity.getOrderStatus())) {
            entity.setOrderStatus(ScmStatus.DRAFT);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(MaterielHeader entity) {
        MaterielHeader old = getById(entity.getHeadId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + entity.getHeadId());
        }
        if (!ScmStatus.DRAFT.equals(old.getOrderStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅草稿订单可编辑");
        }
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        MaterielHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        if (!ScmStatus.DRAFT.equals(old.getOrderStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅草稿订单可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void confirm(String id) {
        MaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        if (!ScmStatus.DRAFT.equals(e.getOrderStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅草稿订单可确认");
        }
        e.setOrderStatus(CONFIRMED);
        super.updateById(e);
    }

    @Override
    public void close(String id) {
        MaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购订单不存在: " + id);
        }
        if (ScmStatus.CANCELLED.equals(e.getOrderStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "订单已关闭");
        }
        e.setOrderStatus(ScmStatus.CANCELLED);
        super.updateById(e);
    }
}
