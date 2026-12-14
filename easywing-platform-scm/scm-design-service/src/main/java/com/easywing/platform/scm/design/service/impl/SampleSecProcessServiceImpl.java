package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleSecProcess;
import com.easywing.platform.scm.design.mapper.SampleSecProcessMapper;
import com.easywing.platform.scm.design.service.SampleSecProcessService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品二次工艺 服务实现
 * <p>
 * 必填：sampleOrderId。
 * 数值非负：processPrice2/merchandiserPrice/merchandiserPrice2。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleSecProcessServiceImpl
        extends ServiceImpl<SampleSecProcessMapper, SampleSecProcess>
        implements SampleSecProcessService {

    @Override
    public boolean save(SampleSecProcess entity) {
        if (!StringUtils.hasText(entity.getSampleOrderId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "sampleOrderId必填");
        if (entity.getProcessPrice2() != null && entity.getProcessPrice2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "processPrice2不可为负");
        if (entity.getMerchandiserPrice() != null && entity.getMerchandiserPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "merchandiserPrice不可为负");
        if (entity.getMerchandiserPrice2() != null && entity.getMerchandiserPrice2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "merchandiserPrice2不可为负");
        return super.save(entity);
    }
}
