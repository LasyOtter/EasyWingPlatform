package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleProcessData;
import com.easywing.platform.scm.design.mapper.SampleProcessDataMapper;
import com.easywing.platform.scm.design.service.SampleProcessDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品工艺数据 服务实现
 * <p>
 * 必填：sampleOrderId。
 * 数值非负：paparCoefficient。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleProcessDataServiceImpl
        extends ServiceImpl<SampleProcessDataMapper, SampleProcessData>
        implements SampleProcessDataService {

    @Override
    public boolean save(SampleProcessData entity) {
        if (!StringUtils.hasText(entity.getSampleOrderId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleOrderId必填");
        if (entity.getPaparCoefficient() != null && entity.getPaparCoefficient() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "paparCoefficient不可为负");
        return super.save(entity);
    }
}
