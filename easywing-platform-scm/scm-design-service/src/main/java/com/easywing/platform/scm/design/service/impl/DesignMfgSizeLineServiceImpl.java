package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DesignMfgSizeLine;
import com.easywing.platform.scm.design.mapper.DesignMfgSizeLineMapper;
import com.easywing.platform.scm.design.service.DesignMfgSizeLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 制造尺码行 服务实现
 * <p>
 * 必填：headId。
 * 数值非负：xSValue/sValue/mValue/lValue/xLValue/xXLValue/xXXLValue/xXXXLValue/xXXXXLValue/fValue/errorValue/stepValue/stepValue2。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignMfgSizeLineServiceImpl
        extends ServiceImpl<DesignMfgSizeLineMapper, DesignMfgSizeLine>
        implements DesignMfgSizeLineService {

    @Override
    public boolean save(DesignMfgSizeLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId必填");
        if (entity.getXSValue() != null && entity.getXSValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "xSValue不可为负");
        if (entity.getSValue() != null && entity.getSValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "sValue不可为负");
        if (entity.getMValue() != null && entity.getMValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mValue不可为负");
        if (entity.getLValue() != null && entity.getLValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "lValue不可为负");
        if (entity.getXLValue() != null && entity.getXLValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "xLValue不可为负");
        if (entity.getXXLValue() != null && entity.getXXLValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "xXLValue不可为负");
        if (entity.getXXXLValue() != null && entity.getXXXLValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "xXXLValue不可为负");
        if (entity.getXXXXLValue() != null && entity.getXXXXLValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "xXXXLValue不可为负");
        if (entity.getXXXXXLValue() != null && entity.getXXXXXLValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "xXXXXLValue不可为负");
        if (entity.getFValue() != null && entity.getFValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "fValue不可为负");
        if (entity.getErrorValue() != null && entity.getErrorValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "errorValue不可为负");
        if (entity.getStepValue() != null && entity.getStepValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "stepValue不可为负");
        if (entity.getStepValue2() != null && entity.getStepValue2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "stepValue2不可为负");
        return super.save(entity);
    }
}
