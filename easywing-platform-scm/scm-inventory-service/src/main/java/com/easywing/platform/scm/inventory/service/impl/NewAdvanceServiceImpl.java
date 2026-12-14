package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.NewAdvance;
import com.easywing.platform.scm.inventory.mapper.NewAdvanceMapper;
import com.easywing.platform.scm.inventory.service.NewAdvanceService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * NewAdvance 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class NewAdvanceServiceImpl extends ServiceImpl<NewAdvanceMapper, NewAdvance> implements NewAdvanceService {

    @Override
    public boolean save(NewAdvance e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(NewAdvance e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(NewAdvance e) {
        if (e.getNewDeliveryDate() == null) { throw new BizException(ErrorCode.MISSING_PARAMETER, "newDeliveryDate 不能为空"); }
        if (e.getOrderQty() != null && e.getOrderQty() < 0) { throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "orderQty 不能为负"); }
    }
}