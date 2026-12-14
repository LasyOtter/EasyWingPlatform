package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.Band;
import com.easywing.platform.scm.purchase.mapper.BandMapper;
import com.easywing.platform.scm.purchase.service.BandService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 波段 服务实现
 * <p>
 * 必填：band。
 * 数值非负：planYear/planQty/planDevQty/planColorQty。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BandServiceImpl
        extends ServiceImpl<BandMapper, Band>
        implements BandService {

    @Override
    public boolean save(Band entity) {
        if (!StringUtils.hasText(entity.getBandName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "band必填");
        if (entity.getPlanYear() != null && entity.getPlanYear() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planYear不可为负");
        if (entity.getPlanQty() != null && entity.getPlanQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planQty不可为负");
        if (entity.getPlanDevQty() != null && entity.getPlanDevQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planDevQty不可为负");
        if (entity.getPlanColorQty() != null && entity.getPlanColorQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planColorQty不可为负");
        return super.save(entity);
    }
}
