package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ProductMtrReg;
import com.easywing.platform.scm.purchase.mapper.ProductMtrRegMapper;
import com.easywing.platform.scm.purchase.service.ProductMtrRegService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 商品物料登记 服务实现
 * <p>
 * 必填：mtrCodeId。
 * 数值非负：poTaxRate/costUnitPrice/costNewUnitPrice/costDispersePrice/costNewDispersePrice/costUnitQty/costNewUnitQty/costWastage。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ProductMtrRegServiceImpl
        extends ServiceImpl<ProductMtrRegMapper, ProductMtrReg>
        implements ProductMtrRegService {

    @Override
    public boolean save(ProductMtrReg entity) {
        if (!StringUtils.hasText(entity.getMtrCodeId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCodeId必填");
        if (entity.getPoTaxRate() != null && entity.getPoTaxRate() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "poTaxRate不可为负");
        if (entity.getCostUnitPrice() != null && entity.getCostUnitPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costUnitPrice不可为负");
        if (entity.getCostNewUnitPrice() != null && entity.getCostNewUnitPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costNewUnitPrice不可为负");
        if (entity.getCostDispersePrice() != null && entity.getCostDispersePrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costDispersePrice不可为负");
        if (entity.getCostNewDispersePrice() != null && entity.getCostNewDispersePrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costNewDispersePrice不可为负");
        if (entity.getCostUnitQty() != null && entity.getCostUnitQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costUnitQty不可为负");
        if (entity.getCostNewUnitQty() != null && entity.getCostNewUnitQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costNewUnitQty不可为负");
        if (entity.getCostWastage() != null && entity.getCostWastage() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "costWastage不可为负");
        return super.save(entity);
    }
}
