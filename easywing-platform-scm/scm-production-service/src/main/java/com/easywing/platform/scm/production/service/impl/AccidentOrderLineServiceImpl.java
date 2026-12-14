package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.AccidentOrderLine;
import com.easywing.platform.scm.production.mapper.AccidentOrderLineMapper;
import com.easywing.platform.scm.production.service.AccidentOrderLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 事故单明细 服务实现
 */
@Service
public class AccidentOrderLineServiceImpl
        extends ServiceImpl<AccidentOrderLineMapper, AccidentOrderLine>
        implements AccidentOrderLineService {

    @Override
    public boolean save(AccidentOrderLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "事故单头(HeadId)必填");
        if (entity.getDeductQty() != null && entity.getDeductQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "扣款数量不可为负");
        if (entity.getDeductAmt() != null && entity.getDeductAmt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "扣款金额不可为负");
        return super.save(entity);
    }
}
