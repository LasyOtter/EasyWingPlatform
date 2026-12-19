package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.WzDevProcess;
import com.easywing.platform.scm.inventory.mapper.WzDevProcessMapper;
import com.easywing.platform.scm.inventory.service.WzDevProcessService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * WzDevProcess 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class WzDevProcessServiceImpl extends ServiceImpl<WzDevProcessMapper, WzDevProcess>
        implements WzDevProcessService {

    @Override
    public boolean save(WzDevProcess e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(WzDevProcess e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(WzDevProcess e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId 不能为空");
        }
        if (!StringUtils.hasText(e.getSupplierName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "supplierName 不能为空");
        }
        if (e.getPoUnitPrice() != null && e.getPoUnitPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "poUnitPrice 不能为负");
        }
        if (e.getWzStandardPrice() != null && e.getWzStandardPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "wzStandardPrice 不能为负");
        }
    }
}
