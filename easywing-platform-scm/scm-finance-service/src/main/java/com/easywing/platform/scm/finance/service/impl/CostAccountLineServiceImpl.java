package com.easywing.platform.scm.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.finance.entity.CostAccountLine;
import com.easywing.platform.scm.finance.mapper.CostAccountLineMapper;
import com.easywing.platform.scm.finance.service.CostAccountLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 采购结算明细 服务实现
 * <p>
 * HeadId 必填，UnitPrice/UnitQty 不可为负。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class CostAccountLineServiceImpl
        extends ServiceImpl<CostAccountLineMapper, CostAccountLine>
        implements CostAccountLineService {

    @Override
    public boolean save(CostAccountLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "结算单头(HeadId)必填");
        }
        validateAmounts(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(CostAccountLine entity) {
        validateAmounts(entity);
        return super.updateById(entity);
    }

    private void validateAmounts(CostAccountLine e) {
        if (e.getUnitPrice() != null && e.getUnitPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "单价(UnitPrice)不可为负");
        if (e.getUnitQty() != null && e.getUnitQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "用量(UnitQty)不可为负");
        if (e.getWastage() != null && e.getWastage() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "损耗(Wastage)不可为负");
    }
}
