package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.MtrReceiveHeader;
import com.easywing.platform.scm.purchase.mapper.MtrReceiveHeaderMapper;
import com.easywing.platform.scm.purchase.service.MtrReceiveHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 收货单 服务实现
 * <p>
 * 覆盖 CRUD，植入收货单号唯一与关联采购订单必填校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrReceiveHeaderServiceImpl extends ServiceImpl<MtrReceiveHeaderMapper, MtrReceiveHeader>
        implements MtrReceiveHeaderService {

    @Override
    public boolean save(MtrReceiveHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(MtrReceiveHeader entity) {
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    private void validateRequired(MtrReceiveHeader e) {
        if (!StringUtils.hasText(e.getPoMtrId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联采购订单(PoMtrId)必填");
        }
    }

    /** 收货单号唯一（排除自身） */
    private void validateOrderNum(MtrReceiveHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<MtrReceiveHeader> q = new LambdaQueryWrapper<>();
        q.eq(MtrReceiveHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(MtrReceiveHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "收货单号已存在: " + e.getOrderNum());
        }
    }
}
