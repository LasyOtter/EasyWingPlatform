package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleDevelopCheck;
import com.easywing.platform.scm.design.mapper.SampleDevelopCheckMapper;
import com.easywing.platform.scm.design.service.SampleDevelopCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 开发评审 服务实现
 * <p>
 * 覆盖 save，植入样品订单必填与评审结论必填校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleDevelopCheckServiceImpl extends ServiceImpl<SampleDevelopCheckMapper, SampleDevelopCheck>
        implements SampleDevelopCheckService {

    @Override
    public boolean save(SampleDevelopCheck entity) {
        if (!StringUtils.hasText(entity.getSampleOrderId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "样品订单(SampleOrderId)必填");
        }
        if (!StringUtils.hasText(entity.getCheckResultCategory())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "评审结论(CheckResultCategory)必填");
        }
        return super.save(entity);
    }
}
