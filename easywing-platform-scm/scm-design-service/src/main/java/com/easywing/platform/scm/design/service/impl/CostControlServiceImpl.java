package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.CostControl;
import com.easywing.platform.scm.design.mapper.CostControlMapper;
import com.easywing.platform.scm.design.service.CostControlService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 成本控制 服务实现
 * <p>
 * 必填：dsId。
 * 数值非负：mtrCost/procCost/secProcTech/accessories。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class CostControlServiceImpl
        extends ServiceImpl<CostControlMapper, CostControl>
        implements CostControlService {

    @Override
    public boolean save(CostControl entity) {
        if (!StringUtils.hasText(entity.getDsId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        if (entity.getMtrCost() != null && entity.getMtrCost() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrCost不可为负");
        if (entity.getProcCost() != null && entity.getProcCost() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "procCost不可为负");
        if (entity.getSecProcTech() != null && entity.getSecProcTech() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "secProcTech不可为负");
        if (entity.getAccessories() != null && entity.getAccessories() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "accessories不可为负");
        return super.save(entity);
    }
}
