package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.BomCostLine;
import com.easywing.platform.scm.design.mapper.BomCostLineMapper;
import com.easywing.platform.scm.design.service.BomCostLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * BOM成本行 服务实现
 * <p>
 * 必填：headId。
 * 数值非负：useNum/level1/level2/level3/level4/level5/mtrPrice/costAmt1/costAmt2/costAmt3/costAmt4/costAmt5。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BomCostLineServiceImpl
        extends ServiceImpl<BomCostLineMapper, BomCostLine>
        implements BomCostLineService {

    @Override
    public boolean save(BomCostLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId必填");
        if (entity.getUseNum() != null && entity.getUseNum() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "useNum不可为负");
        if (entity.getLevel1() != null && entity.getLevel1() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "level1不可为负");
        if (entity.getLevel2() != null && entity.getLevel2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "level2不可为负");
        if (entity.getLevel3() != null && entity.getLevel3() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "level3不可为负");
        if (entity.getLevel4() != null && entity.getLevel4() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "level4不可为负");
        if (entity.getLevel5() != null && entity.getLevel5() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "level5不可为负");
        if (entity.getMtrPrice() != null && entity.getMtrPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPrice不可为负");
        if (entity.getCostAmt1() != null && entity.getCostAmt1() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costAmt1不可为负");
        if (entity.getCostAmt2() != null && entity.getCostAmt2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costAmt2不可为负");
        if (entity.getCostAmt3() != null && entity.getCostAmt3() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costAmt3不可为负");
        if (entity.getCostAmt4() != null && entity.getCostAmt4() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costAmt4不可为负");
        if (entity.getCostAmt5() != null && entity.getCostAmt5() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costAmt5不可为负");
        return super.save(entity);
    }
}
