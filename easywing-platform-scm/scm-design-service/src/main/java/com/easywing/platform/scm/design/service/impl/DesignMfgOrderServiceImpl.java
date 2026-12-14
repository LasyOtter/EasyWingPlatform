package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DesignMfgOrder;
import com.easywing.platform.scm.design.mapper.DesignMfgOrderMapper;
import com.easywing.platform.scm.design.service.DesignMfgOrderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 生产制造单 服务实现
 * <p>
 * 覆盖 CRUD，植入制造单编号唯一与关联设计必填校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignMfgOrderServiceImpl extends ServiceImpl<DesignMfgOrderMapper, DesignMfgOrder>
        implements DesignMfgOrderService {

    @Override
    public boolean save(DesignMfgOrder entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(DesignMfgOrder entity) {
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    private void validateRequired(DesignMfgOrder e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DsId)必填");
        }
        if (!StringUtils.hasText(e.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "制造单编号(OrderNum)必填");
        }
    }

    /** 制造单编号唯一（排除自身） */
    private void validateOrderNum(DesignMfgOrder e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<DesignMfgOrder> q = new LambdaQueryWrapper<>();
        q.eq(DesignMfgOrder::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getId())) {
            q.ne(DesignMfgOrder::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "制造单编号已存在: " + e.getOrderNum());
        }
    }
}
