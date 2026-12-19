package com.easywing.platform.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.CustomerSettlement;
import com.easywing.platform.scm.sales.mapper.CustomerSettlementMapper;
import com.easywing.platform.scm.sales.service.CustomerSettlementService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 客户结算信息 服务实现（扩展需求 2）
 * <p>
 * CustomerId必填，同一客户仅一条结算信息（一对一）；
 * 账期天数/税率非负。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class CustomerSettlementServiceImpl extends ServiceImpl<CustomerSettlementMapper, CustomerSettlement>
        implements CustomerSettlementService {

    @Override
    public boolean save(CustomerSettlement entity) {
        validate(entity, false);
        return super.save(entity);
    }

    @Override
    public boolean updateById(CustomerSettlement entity) {
        validate(entity, true);
        return super.updateById(entity);
    }

    private void validate(CustomerSettlement e, boolean excludeSelf) {
        if (!StringUtils.hasText(e.getCustomerId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "客户(CustomerId)必填");
        }
        var q = lambdaQuery().eq(CustomerSettlement::getCustomerId, e.getCustomerId());
        if (excludeSelf) {
            q.ne(CustomerSettlement::getId, e.getId());
        }
        if (q.exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该客户已存在结算信息，请直接编辑");
        }
        if (e.getCreditDays() != null && e.getCreditDays() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "账期天数不可为负");
        }
        if (e.getTaxRate() != null && e.getTaxRate() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "税率不可为负");
        }
    }
}
