package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.AutoProduct1;
import com.easywing.platform.scm.purchase.mapper.AutoProduct1Mapper;
import com.easywing.platform.scm.purchase.service.AutoProduct1Service;
import org.springframework.stereotype.Service;

/**
 * 自动下单明细 服务实现
 * <p>
 * 数值非负：standardPriceCpt/standardPrice/standardPrice2/onePrice/tagPrice/tagPriceCpt/tagPriceMax/processCost/priceLevel1/priceLevel2/priceLevel3/priceLevel4/priceLevel5/disperseQty/defTotal/handTotal/qtyXS/qtyS/qtyM/qtyL/qtyXL/qtyXXL/qtyXXXL/qtyXXXXL/qtyXXXXXL/qtyFreeSize/taoPer/qtyTotal/spuTotal/spuCountAvg。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AutoProduct1ServiceImpl
        extends ServiceImpl<AutoProduct1Mapper, AutoProduct1>
        implements AutoProduct1Service {

    @Override
    public boolean save(AutoProduct1 entity) {
        if (entity.getStandardPriceCpt() != null && entity.getStandardPriceCpt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "standardPriceCpt不可为负");
        if (entity.getStandardPrice() != null && entity.getStandardPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "standardPrice不可为负");
        if (entity.getStandardPrice2() != null && entity.getStandardPrice2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "standardPrice2不可为负");
        if (entity.getOnePrice() != null && entity.getOnePrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "onePrice不可为负");
        if (entity.getTagPrice() != null && entity.getTagPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "tagPrice不可为负");
        if (entity.getTagPriceCpt() != null && entity.getTagPriceCpt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "tagPriceCpt不可为负");
        if (entity.getTagPriceMax() != null && entity.getTagPriceMax() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "tagPriceMax不可为负");
        if (entity.getProcessCost() != null && entity.getProcessCost() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "processCost不可为负");
        if (entity.getPriceLevel1() != null && entity.getPriceLevel1() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceLevel1不可为负");
        if (entity.getPriceLevel2() != null && entity.getPriceLevel2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceLevel2不可为负");
        if (entity.getPriceLevel3() != null && entity.getPriceLevel3() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceLevel3不可为负");
        if (entity.getPriceLevel4() != null && entity.getPriceLevel4() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceLevel4不可为负");
        if (entity.getPriceLevel5() != null && entity.getPriceLevel5() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "priceLevel5不可为负");
        if (entity.getDisperseQty() != null && entity.getDisperseQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "disperseQty不可为负");
        if (entity.getDefTotal() != null && entity.getDefTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "defTotal不可为负");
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
        if (entity.getTaoPer() != null && entity.getTaoPer() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "taoPer不可为负");
        if (entity.getQtyTotal() != null && entity.getQtyTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "qtyTotal不可为负");
        if (entity.getSpuTotal() != null && entity.getSpuTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "spuTotal不可为负");
        if (entity.getSpuCountAvg() != null && entity.getSpuCountAvg() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "spuCountAvg不可为负");
        return super.save(entity);
    }
}
