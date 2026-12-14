package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleLoan;
import com.easywing.platform.scm.design.mapper.SampleLoanMapper;
import com.easywing.platform.scm.design.service.SampleLoanService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品借用 服务实现
 * <p>
 * 必填：sampleId/loanUser。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleLoanServiceImpl
        extends ServiceImpl<SampleLoanMapper, SampleLoan>
        implements SampleLoanService {

    @Override
    public boolean save(SampleLoan entity) {
        if (!StringUtils.hasText(entity.getSampleId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleId必填");
        if (!StringUtils.hasText(entity.getLoanUser()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "loanUser必填");
        return super.save(entity);
    }
}
