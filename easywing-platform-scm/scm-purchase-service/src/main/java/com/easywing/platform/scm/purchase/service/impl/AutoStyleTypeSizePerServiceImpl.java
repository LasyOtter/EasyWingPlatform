package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.AutoStyleTypeSizePer;
import com.easywing.platform.scm.purchase.mapper.AutoStyleTypeSizePerMapper;
import com.easywing.platform.scm.purchase.service.AutoStyleTypeSizePerService;
import org.springframework.stereotype.Service;

/**
 * 款型尺码占比 服务实现
 * <p>
 * 数值非负：perXS/perS/perM/perL/perXL/perXXL/perXXXL/perXXXXL/perXXXXXL/perFreeSize。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AutoStyleTypeSizePerServiceImpl
        extends ServiceImpl<AutoStyleTypeSizePerMapper, AutoStyleTypeSizePer>
        implements AutoStyleTypeSizePerService {

    @Override
    public boolean save(AutoStyleTypeSizePer entity) {
        if (entity.getPerXS() != null && entity.getPerXS() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perXS不可为负");
        if (entity.getPerS() != null && entity.getPerS() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perS不可为负");
        if (entity.getPerM() != null && entity.getPerM() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perM不可为负");
        if (entity.getPerL() != null && entity.getPerL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perL不可为负");
        if (entity.getPerXL() != null && entity.getPerXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perXL不可为负");
        if (entity.getPerXXL() != null && entity.getPerXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perXXL不可为负");
        if (entity.getPerXXXL() != null && entity.getPerXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perXXXL不可为负");
        if (entity.getPerXXXXL() != null && entity.getPerXXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perXXXXL不可为负");
        if (entity.getPerXXXXXL() != null && entity.getPerXXXXXL() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perXXXXXL不可为负");
        if (entity.getPerFreeSize() != null && entity.getPerFreeSize() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "perFreeSize不可为负");
        return super.save(entity);
    }
}
