package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.BomCostHeader;
import com.easywing.platform.scm.design.mapper.BomCostHeaderMapper;
import com.easywing.platform.scm.design.service.BomCostHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * BOM成本头 服务实现
 * <p>
 * 必填：bomHeadId。
 * 数值非负：bomCost1/bomCost2/bomCost3/bomCost4/bomCost5/tax。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BomCostHeaderServiceImpl
        extends ServiceImpl<BomCostHeaderMapper, BomCostHeader>
        implements BomCostHeaderService {

    @Override
    public boolean save(BomCostHeader entity) {
        if (!StringUtils.hasText(entity.getBomHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "bomHeadId必填");
        if (entity.getBomCost1() != null && entity.getBomCost1() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "bomCost1不可为负");
        if (entity.getBomCost2() != null && entity.getBomCost2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "bomCost2不可为负");
        if (entity.getBomCost3() != null && entity.getBomCost3() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "bomCost3不可为负");
        if (entity.getBomCost4() != null && entity.getBomCost4() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "bomCost4不可为负");
        if (entity.getBomCost5() != null && entity.getBomCost5() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "bomCost5不可为负");
        if (entity.getTax() != null && entity.getTax() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "tax不可为负");
        return super.save(entity);
    }
}
