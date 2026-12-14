package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.AutoProductDefPoQty;
import com.easywing.platform.scm.purchase.mapper.AutoProductDefPoQtyMapper;
import com.easywing.platform.scm.purchase.service.AutoProductDefPoQtyService;
import org.springframework.stereotype.Service;

/**
 * 自动下单默认量 服务实现
 * <p>
 * 数值非负：newDateBeginNum/newDateEndNum/newPriceBegin/newPriceEnd/costPriceBegin/costPriceEnd/poQty。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AutoProductDefPoQtyServiceImpl
        extends ServiceImpl<AutoProductDefPoQtyMapper, AutoProductDefPoQty>
        implements AutoProductDefPoQtyService {

    @Override
    public boolean save(AutoProductDefPoQty entity) {
        if (entity.getNewDateBeginNum() != null && entity.getNewDateBeginNum() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "newDateBeginNum不可为负");
        if (entity.getNewDateEndNum() != null && entity.getNewDateEndNum() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "newDateEndNum不可为负");
        if (entity.getNewPriceBegin() != null && entity.getNewPriceBegin() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "newPriceBegin不可为负");
        if (entity.getNewPriceEnd() != null && entity.getNewPriceEnd() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "newPriceEnd不可为负");
        if (entity.getCostPriceBegin() != null && entity.getCostPriceBegin() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costPriceBegin不可为负");
        if (entity.getCostPriceEnd() != null && entity.getCostPriceEnd() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costPriceEnd不可为负");
        if (entity.getPoQty() != null && entity.getPoQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "poQty不可为负");
        return super.save(entity);
    }
}
