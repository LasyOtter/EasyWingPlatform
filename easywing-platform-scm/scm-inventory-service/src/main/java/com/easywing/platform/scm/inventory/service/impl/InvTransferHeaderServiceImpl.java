package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.InvTransferHeader;
import com.easywing.platform.scm.inventory.mapper.InvTransferHeaderMapper;
import com.easywing.platform.scm.inventory.service.InvTransferHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 库存调拨单 服务实现
 * <p>
 * 覆盖 CRUD，植入调拨单号唯一与调出/调入仓库必填且不同校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class InvTransferHeaderServiceImpl extends ServiceImpl<InvTransferHeaderMapper, InvTransferHeader>
        implements InvTransferHeaderService {

    @Override
    public boolean save(InvTransferHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(InvTransferHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    private void validateRequired(InvTransferHeader e) {
        if (!StringUtils.hasText(e.getWarehouseIdOut())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "调出仓库(WarehouseIdOut)必填");
        }
        if (!StringUtils.hasText(e.getWarehouseIdIn())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "调入仓库(WarehouseIdIn)必填");
        }
        if (e.getWarehouseIdOut().equals(e.getWarehouseIdIn())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "调出仓库与调入仓库不可相同");
        }
    }

    /** 调拨单号唯一（排除自身） */
    private void validateOrderNum(InvTransferHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<InvTransferHeader> q = new LambdaQueryWrapper<>();
        q.eq(InvTransferHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(InvTransferHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "调拨单号已存在: " + e.getOrderNum());
        }
    }
}
