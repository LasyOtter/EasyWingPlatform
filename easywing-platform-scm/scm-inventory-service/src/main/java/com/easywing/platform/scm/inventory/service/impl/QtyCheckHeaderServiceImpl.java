package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.QtyCheckHeader;
import com.easywing.platform.scm.inventory.mapper.QtyCheckHeaderMapper;
import com.easywing.platform.scm.inventory.service.QtyCheckHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 盘点单 服务实现
 * <p>
 * 覆盖 CRUD，植入盘点单号唯一校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QtyCheckHeaderServiceImpl extends ServiceImpl<QtyCheckHeaderMapper, QtyCheckHeader>
        implements QtyCheckHeaderService {

    @Override
    public boolean save(QtyCheckHeader entity) {
        validateOrderNum(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(QtyCheckHeader entity) {
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    /** 盘点单号唯一（排除自身） */
    private void validateOrderNum(QtyCheckHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<QtyCheckHeader> q = new LambdaQueryWrapper<>();
        q.eq(QtyCheckHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(QtyCheckHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "盘点单号已存在: " + e.getOrderNum());
        }
    }
}
