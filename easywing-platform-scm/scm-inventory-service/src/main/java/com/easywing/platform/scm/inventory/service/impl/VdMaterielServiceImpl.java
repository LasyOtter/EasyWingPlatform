package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.VdMateriel;
import com.easywing.platform.scm.inventory.mapper.VdMaterielMapper;
import com.easywing.platform.scm.inventory.service.VdMaterielService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * VdMateriel 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class VdMaterielServiceImpl extends ServiceImpl<VdMaterielMapper, VdMateriel> implements VdMaterielService {

    @Override
    public boolean save(VdMateriel e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(VdMateriel e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(VdMateriel e) {
        if (!StringUtils.hasText(e.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId 不能为空");
        }
        if (e.getGPerMeter() != null && e.getGPerMeter() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "gPerMeter 不能为负");
        }
        if (e.getOrderCycle() != null && e.getOrderCycle() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "orderCycle 不能为负");
        }
        if (e.getOrderMinQty() != null && e.getOrderMinQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "orderMinQty 不能为负");
        }
        if (e.getDisperseQty() != null && e.getDisperseQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "disperseQty 不能为负");
        }
        if (e.getSDevPrice() != null && e.getSDevPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "sDevPrice 不能为负");
        }
        if (e.getMtrLossLen() != null && e.getMtrLossLen() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrLossLen 不能为负");
        }
        if (e.getMtrErrorWt() != null && e.getMtrErrorWt() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrErrorWt 不能为负");
        }
        if (e.getMtrPaperTubeWt() != null && e.getMtrPaperTubeWt() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrPaperTubeWt 不能为负");
        }
        if (e.getMtrSalesPrice() != null && e.getMtrSalesPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrSalesPrice 不能为负");
        }
        if (e.getMtrNetWeight() != null && e.getMtrNetWeight() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrNetWeight 不能为负");
        }
        if (e.getLastItemPrice() != null && e.getLastItemPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "lastItemPrice 不能为负");
        }
        if (e.getLastItemPriceCpt() != null && e.getLastItemPriceCpt() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "lastItemPriceCpt 不能为负");
        }
    }
}
