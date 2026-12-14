package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.finance.entity.PrePayLine;
import com.easywing.platform.scm.finance.mapper.PrePayLineMapper;
import com.easywing.platform.scm.finance.service.PrePayLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * 预付款明细 服务实现
 * <p>
 * HeadId必填，PrePayAmt不可为负，PrePayPer在[0,100]。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PrePayLineServiceImpl
        extends ServiceImpl<PrePayLineMapper, PrePayLine>
        implements PrePayLineService {

    @Override
    public boolean save(PrePayLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "预付款单头(HeadId)必填");
        }
        validateAmounts(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(PrePayLine entity) {
        validateAmounts(entity);
        return super.updateById(entity);
    }

    private void validateAmounts(PrePayLine e) {
        if (e.getPrePayAmt() != null && e.getPrePayAmt().compareTo(BigDecimal.ZERO) < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "预付金额(PrePayAmt)不可为负");
        if (e.getPrePayPer() != null) {
            if (e.getPrePayPer().compareTo(BigDecimal.ZERO) < 0 ||
                e.getPrePayPer().compareTo(new BigDecimal("100")) > 0)
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "预付比例(PrePayPer)须在0-100之间");
        }
    }
}
