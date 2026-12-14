package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.finance.entity.AccountLine;
import com.easywing.platform.scm.finance.mapper.AccountLineMapper;
import com.easywing.platform.scm.finance.service.AccountLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 应付明细 服务实现
 * <p>
 * HeadId必填，UnitPrice/TotalAmt不可为负。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AccountLineServiceImpl
        extends ServiceImpl<AccountLineMapper, AccountLine>
        implements AccountLineService {

    @Override
    public boolean save(AccountLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "应付账款头(HeadId)必填");
        }
        validateAmounts(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(AccountLine entity) {
        validateAmounts(entity);
        return super.updateById(entity);
    }

    private void validateAmounts(AccountLine e) {
        if (e.getUnitPrice() != null && e.getUnitPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "单价(UnitPrice)不可为负");
        if (e.getTotalAmt() != null && e.getTotalAmt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "金额(TotalAmt)不可为负");
    }
}
