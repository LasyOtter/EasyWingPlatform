package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.Ingredients;
import com.easywing.platform.scm.design.mapper.IngredientsMapper;
import com.easywing.platform.scm.design.service.IngredientsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 配料 服务实现
 * <p>
 * 必填：dsId/itemName。
 * 数值非负：unitQty/costAmt。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class IngredientsServiceImpl
        extends ServiceImpl<IngredientsMapper, Ingredients>
        implements IngredientsService {

    @Override
    public boolean save(Ingredients entity) {
        if (!StringUtils.hasText(entity.getDsId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        if (!StringUtils.hasText(entity.getItemName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "itemName必填");
        if (entity.getUnitQty() != null && entity.getUnitQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "unitQty不可为负");
        if (entity.getCostAmt() != null && entity.getCostAmt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costAmt不可为负");
        return super.save(entity);
    }
}
