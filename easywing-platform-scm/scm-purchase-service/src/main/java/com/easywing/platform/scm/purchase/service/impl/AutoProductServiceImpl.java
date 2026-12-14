package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.AutoProduct;
import com.easywing.platform.scm.purchase.mapper.AutoProductMapper;
import com.easywing.platform.scm.purchase.service.AutoProductService;
import org.springframework.stereotype.Service;

/**
 * 自动下单 服务实现
 * <p>
 * 数值非负：taoPer/handTotal/qtyXS/qtyS/qtyM/qtyL/qtyXL/qtyXXL/qtyXXXL/qtyXXXXL/qtyXXXXXL/qtyFreeSize/qtyTotal。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AutoProductServiceImpl
        extends ServiceImpl<AutoProductMapper, AutoProduct>
        implements AutoProductService {

    @Override
    public boolean save(AutoProduct entity) {
        if (entity.getTaoPer() != null && entity.getTaoPer() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "taoPer不可为负");
        if (entity.getHandTotal() != null && entity.getHandTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "handTotal不可为负");
        if (entity.getQtyXS() != null && entity.getQtyXS() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyXS不可为负");
        if (entity.getQtyS() != null && entity.getQtyS() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyS不可为负");
        if (entity.getQtyM() != null && entity.getQtyM() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyM不可为负");
        if (entity.getQtyL() != null && entity.getQtyL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyL不可为负");
        if (entity.getQtyXL() != null && entity.getQtyXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyXL不可为负");
        if (entity.getQtyXXL() != null && entity.getQtyXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyXXL不可为负");
        if (entity.getQtyXXXL() != null && entity.getQtyXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyXXXL不可为负");
        if (entity.getQtyXXXXL() != null && entity.getQtyXXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyXXXXL不可为负");
        if (entity.getQtyXXXXXL() != null && entity.getQtyXXXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyXXXXXL不可为负");
        if (entity.getQtyFreeSize() != null && entity.getQtyFreeSize() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyFreeSize不可为负");
        if (entity.getQtyTotal() != null && entity.getQtyTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyTotal不可为负");
        return super.save(entity);
    }
}
