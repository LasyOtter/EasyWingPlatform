package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleReturn;
import com.easywing.platform.scm.design.mapper.SampleReturnMapper;
import com.easywing.platform.scm.design.service.SampleReturnService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品归还 服务实现
 * <p>
 * 必填：sampleId/returnUser。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleReturnServiceImpl
        extends ServiceImpl<SampleReturnMapper, SampleReturn>
        implements SampleReturnService {

    @Override
    public boolean save(SampleReturn entity) {
        if (!StringUtils.hasText(entity.getSampleId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleId必填");
        if (!StringUtils.hasText(entity.getReturnUser()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "returnUser必填");
        return super.save(entity);
    }
}
