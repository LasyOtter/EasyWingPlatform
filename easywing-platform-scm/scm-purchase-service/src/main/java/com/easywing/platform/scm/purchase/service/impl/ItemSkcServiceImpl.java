package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemSkc;
import com.easywing.platform.scm.purchase.mapper.ItemSkcMapper;
import com.easywing.platform.scm.purchase.service.ItemSkcService;
import org.springframework.stereotype.Service;

/**
 * SKC行 服务实现
 * <p>
 * 数值非负：qtyXS/qtyS/qtyM/qtyL/qtyXL/qtyXXL/qtyXXXL/qtyXXXXL/qtyFreeSize/qtyTotal/taoPer。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemSkcServiceImpl
        extends ServiceImpl<ItemSkcMapper, ItemSkc>
        implements ItemSkcService {

    @Override
    public boolean save(ItemSkc entity) {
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
        if (entity.getQtyFreeSize() != null && entity.getQtyFreeSize() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyFreeSize不可为负");
        if (entity.getQtyTotal() != null && entity.getQtyTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyTotal不可为负");
        if (entity.getTaoPer() != null && entity.getTaoPer() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "taoPer不可为负");
        return super.save(entity);
    }
}
