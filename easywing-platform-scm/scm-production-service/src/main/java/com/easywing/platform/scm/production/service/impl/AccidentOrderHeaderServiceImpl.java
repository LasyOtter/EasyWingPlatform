package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.AccidentOrderHeader;
import com.easywing.platform.scm.production.mapper.AccidentOrderHeaderMapper;
import com.easywing.platform.scm.production.service.AccidentOrderHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 事故单 服务实现
 * <p>
 * OrderNum唯一，DeductReason必填，DeductQty/DeductAmt不可为负。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AccidentOrderHeaderServiceImpl extends ServiceImpl<AccidentOrderHeaderMapper, AccidentOrderHeader>
        implements AccidentOrderHeaderService {

    @Override
    public boolean save(AccidentOrderHeader entity) {
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "事故单号(OrderNum)必填");
        }
        if (!StringUtils.hasText(entity.getDeductReason())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "扣款原因(DeductReason)必填");
        }
        boolean dup = lambdaQuery()
                .eq(AccidentOrderHeader::getOrderNum, entity.getOrderNum())
                .exists();
        if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "事故单号已存在: " + entity.getOrderNum());
        validateAmounts(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(AccidentOrderHeader entity) {
        if (StringUtils.hasText(entity.getOrderNum())) {
            boolean dup = lambdaQuery()
                    .eq(AccidentOrderHeader::getOrderNum, entity.getOrderNum())
                    .ne(AccidentOrderHeader::getHeadId, entity.getHeadId())
                    .exists();
            if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "事故单号已存在: " + entity.getOrderNum());
        }
        validateAmounts(entity);
        return super.updateById(entity);
    }

    private void validateAmounts(AccidentOrderHeader e) {
        if (e.getDeductQty() != null && e.getDeductQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "扣款数量(DeductQty)不可为负");
        if (e.getDeductAmt() != null && e.getDeductAmt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "扣款金额(DeductAmt)不可为负");
    }
}
