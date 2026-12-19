package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.TakeMtrOutHeader;
import com.easywing.platform.scm.inventory.mapper.TakeMtrOutHeaderMapper;
import com.easywing.platform.scm.inventory.service.TakeMtrOutHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 出库单 服务实现
 * <p>
 * 覆盖 CRUD，植入出库单号唯一与关联领料单必填校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TakeMtrOutHeaderServiceImpl extends ServiceImpl<TakeMtrOutHeaderMapper, TakeMtrOutHeader>
        implements TakeMtrOutHeaderService {

    @Override
    public boolean save(TakeMtrOutHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(TakeMtrOutHeader entity) {
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    private void validateRequired(TakeMtrOutHeader e) {
        if (!StringUtils.hasText(e.getTakeMtrId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联领料单(TakeMtrId)必填");
        }
    }

    /** 出库单号唯一（排除自身） */
    private void validateOrderNum(TakeMtrOutHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<TakeMtrOutHeader> q = new LambdaQueryWrapper<>();
        q.eq(TakeMtrOutHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(TakeMtrOutHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "出库单号已存在: " + e.getOrderNum());
        }
    }
}
