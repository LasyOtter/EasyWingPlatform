package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProcCostHeader;
import com.easywing.platform.scm.design.mapper.ItemProcCostHeaderMapper;
import com.easywing.platform.scm.design.service.ItemProcCostHeaderService;
import org.springframework.stereotype.Service;

/**
 * 工序成本头 服务实现
 * <p>
 * 数值非负：mtrCoefficient/priceCoefficient/mtrCoefficientValue/processCostMulit/totalPrice/totalCost。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProcCostHeaderServiceImpl
        extends ServiceImpl<ItemProcCostHeaderMapper, ItemProcCostHeader>
        implements ItemProcCostHeaderService {

    @Override
    public boolean save(ItemProcCostHeader entity) {
        if (entity.getMtrCoefficient() != null && entity.getMtrCoefficient() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrCoefficient不可为负");
        if (entity.getPriceCoefficient() != null && entity.getPriceCoefficient() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceCoefficient不可为负");
        if (entity.getMtrCoefficientValue() != null && entity.getMtrCoefficientValue() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrCoefficientValue不可为负");
        if (entity.getProcessCostMulit() != null && entity.getProcessCostMulit() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "processCostMulit不可为负");
        if (entity.getTotalPrice() != null && entity.getTotalPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "totalPrice不可为负");
        if (entity.getTotalCost() != null && entity.getTotalCost() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "totalCost不可为负");
        return super.save(entity);
    }
}
