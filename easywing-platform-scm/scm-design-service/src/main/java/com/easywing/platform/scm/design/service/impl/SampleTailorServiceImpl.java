package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleTailor;
import com.easywing.platform.scm.design.mapper.SampleTailorMapper;
import com.easywing.platform.scm.design.service.SampleTailorService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品裁剪 服务实现
 * <p>
 * 必填：sampleOrderId。
 * 数值非负：tailorUnitPrice/jxAmt。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleTailorServiceImpl
        extends ServiceImpl<SampleTailorMapper, SampleTailor>
        implements SampleTailorService {

    @Override
    public boolean save(SampleTailor entity) {
        if (!StringUtils.hasText(entity.getSampleOrderId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleOrderId必填");
        if (entity.getTailorUnitPrice() != null && entity.getTailorUnitPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "tailorUnitPrice不可为负");
        if (entity.getJxAmt() != null && entity.getJxAmt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "jxAmt不可为负");
        return super.save(entity);
    }
}
