package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.BaseIngredients;
import com.easywing.platform.scm.design.mapper.BaseIngredientsMapper;
import com.easywing.platform.scm.design.service.BaseIngredientsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 基础配料 服务实现
 * <p>
 * 必填：vdCode/itemName。
 * 数值非负：basePrice/increaseInch/reducingInch。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BaseIngredientsServiceImpl
        extends ServiceImpl<BaseIngredientsMapper, BaseIngredients>
        implements BaseIngredientsService {

    @Override
    public boolean save(BaseIngredients entity) {
        if (!StringUtils.hasText(entity.getVdCode()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdCode必填");
        if (!StringUtils.hasText(entity.getItemName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "itemName必填");
        if (entity.getBasePrice() != null && entity.getBasePrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "basePrice不可为负");
        if (entity.getIncreaseInch() != null && entity.getIncreaseInch() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "increaseInch不可为负");
        if (entity.getReducingInch() != null && entity.getReducingInch() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "reducingInch不可为负");
        return super.save(entity);
    }
}
