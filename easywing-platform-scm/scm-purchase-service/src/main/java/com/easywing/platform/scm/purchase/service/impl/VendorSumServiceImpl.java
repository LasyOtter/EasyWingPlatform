package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.VendorSum;
import com.easywing.platform.scm.purchase.mapper.VendorSumMapper;
import com.easywing.platform.scm.purchase.service.VendorSumService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 供应商采购汇总 服务实现
 * <p>
 * 必填：vdId。
 * 数值非负：mtrPoAmtTotal/mtrPoAmtTotalCurM/mtrPoAmtTotal1M/mtrPoAmtTotal1Y/mtrPoAmtTotalPre1stM/mtrPoAmtTotal6M/mtrPoMtrSpuCountTotal/mtrPoMtrSkcCountTotal。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class VendorSumServiceImpl
        extends ServiceImpl<VendorSumMapper, VendorSum>
        implements VendorSumService {

    @Override
    public boolean save(VendorSum entity) {
        if (!StringUtils.hasText(entity.getVdId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId必填");
        if (entity.getMtrPoAmtTotal() != null && entity.getMtrPoAmtTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoAmtTotal不可为负");
        if (entity.getMtrPoAmtTotalCurM() != null && entity.getMtrPoAmtTotalCurM() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoAmtTotalCurM不可为负");
        if (entity.getMtrPoAmtTotal1M() != null && entity.getMtrPoAmtTotal1M() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoAmtTotal1M不可为负");
        if (entity.getMtrPoAmtTotal1Y() != null && entity.getMtrPoAmtTotal1Y() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoAmtTotal1Y不可为负");
        if (entity.getMtrPoAmtTotalPre1stM() != null && entity.getMtrPoAmtTotalPre1stM() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoAmtTotalPre1stM不可为负");
        if (entity.getMtrPoAmtTotal6M() != null && entity.getMtrPoAmtTotal6M() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoAmtTotal6M不可为负");
        if (entity.getMtrPoMtrSpuCountTotal() != null && entity.getMtrPoMtrSpuCountTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoMtrSpuCountTotal不可为负");
        if (entity.getMtrPoMtrSkcCountTotal() != null && entity.getMtrPoMtrSkcCountTotal() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPoMtrSkcCountTotal不可为负");
        return super.save(entity);
    }
}
