package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.Style;
import com.easywing.platform.scm.purchase.mapper.StyleMapper;
import com.easywing.platform.scm.purchase.service.StyleService;
import org.springframework.stereotype.Service;

/**
 * 计划款式 服务实现
 * <p>
 * 覆盖 save，植入计划年份必填与成本上下限校验（下限 ≤ 标准价 ≤ 上限）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StyleServiceImpl extends ServiceImpl<StyleMapper, Style> implements StyleService {

    @Override
    public boolean save(Style entity) {
        if (entity.getPlanYear() == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "计划年份(PlanYear)必填");
        }
        validateCostRange(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(Style entity) {
        validateCostRange(entity);
        return super.updateById(entity);
    }

    /** 成本上下限校验：下限 ≤ 标准价 ≤ 上限 */
    private void validateCostRange(Style e) {
        Double standard = e.getCostStandardPrice();
        Double lower = e.getCostLowerLimit();
        Double upper = e.getCostUpperLimit();
        if (standard == null) {
            return;
        }
        if (lower != null && standard < lower) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "成本标准价不能低于下限");
        }
        if (upper != null && standard > upper) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "成本标准价不能高于上限");
        }
        if (lower != null && upper != null && lower > upper) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "成本下限不能高于上限");
        }
    }
}
