package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleOutProcess;
import com.easywing.platform.scm.design.mapper.SampleOutProcessMapper;
import com.easywing.platform.scm.design.service.SampleOutProcessService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品外发工艺 服务实现
 * <p>
 * 必填：sampleOrderId。
 * 数值非负：processPrice。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleOutProcessServiceImpl
        extends ServiceImpl<SampleOutProcessMapper, SampleOutProcess>
        implements SampleOutProcessService {

    @Override
    public boolean save(SampleOutProcess entity) {
        if (!StringUtils.hasText(entity.getSampleOrderId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleOrderId必填");
        if (entity.getProcessPrice() != null && entity.getProcessPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "processPrice不可为负");
        return super.save(entity);
    }
}
