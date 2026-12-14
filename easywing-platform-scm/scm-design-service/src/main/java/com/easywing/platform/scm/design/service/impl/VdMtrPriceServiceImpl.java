package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.VdMtrPrice;
import com.easywing.platform.scm.design.mapper.VdMtrPriceMapper;
import com.easywing.platform.scm.design.service.VdMtrPriceService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 供应商物料价格 服务实现
 * <p>
 * 必填：vdMtrId。
 * 数值非负：itemPrice/taxPoint/itemPriceCpt。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class VdMtrPriceServiceImpl
        extends ServiceImpl<VdMtrPriceMapper, VdMtrPrice>
        implements VdMtrPriceService {

    @Override
    public boolean save(VdMtrPrice entity) {
        if (!StringUtils.hasText(entity.getVdMtrId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdMtrId必填");
        if (entity.getItemPrice() != null && entity.getItemPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "itemPrice不可为负");
        if (entity.getTaxPoint() != null && entity.getTaxPoint() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "taxPoint不可为负");
        if (entity.getItemPriceCpt() != null && entity.getItemPriceCpt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "itemPriceCpt不可为负");
        validateValidityOverlap(entity);
        return super.save(entity);
    }

    /** 定标有效期不得与同供应商同物料历史价格重叠（Task 48） */
    private void validateValidityOverlap(VdMtrPrice entity) {
        if (!StringUtils.hasText(entity.getVdId()) || !StringUtils.hasText(entity.getVdMtrId())) {
            return;
        }
        java.time.LocalDateTime newStart = entity.getStartDate() != null
                ? entity.getStartDate() : java.time.LocalDateTime.now();
        java.time.LocalDateTime newEnd = entity.getEndDate() != null
                ? entity.getEndDate() : java.time.LocalDateTime.MAX;
        if (newEnd.isBefore(newStart)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "价格有效期结束日期不得早于开始日期");
        }
        java.util.List<VdMtrPrice> history = lambdaQuery()
                .eq(VdMtrPrice::getVdId, entity.getVdId())
                .eq(VdMtrPrice::getVdMtrId, entity.getVdMtrId())
                .list();
        for (VdMtrPrice h : history) {
            java.time.LocalDateTime hStart = h.getStartDate() != null
                    ? h.getStartDate() : java.time.LocalDateTime.MIN;
            java.time.LocalDateTime hEnd = h.getEndDate() != null
                    ? h.getEndDate() : java.time.LocalDateTime.MAX;
            if (!newStart.isAfter(hEnd) && !hStart.isAfter(newEnd)) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION,
                        "供应商物料价格有效期与历史价格重叠");
            }
        }
    }
}
