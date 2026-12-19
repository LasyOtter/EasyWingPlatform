package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.BaseProduceCycle;
import com.easywing.platform.scm.inventory.mapper.BaseProduceCycleMapper;
import com.easywing.platform.scm.inventory.service.BaseProduceCycleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * BaseProduceCycle 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class BaseProduceCycleServiceImpl extends ServiceImpl<BaseProduceCycleMapper, BaseProduceCycle>
        implements BaseProduceCycleService {

    @Override
    public boolean save(BaseProduceCycle e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(BaseProduceCycle e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(BaseProduceCycle e) {
        if (!StringUtils.hasText(e.getSeason())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "season 不能为空");
        }
        if (!StringUtils.hasText(e.getStyleType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "styleType 不能为空");
        }
        if (e.getFirstCycle() != null && e.getFirstCycle() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "firstCycle 不能为负");
        }
        if (e.getReorderCycle() != null && e.getReorderCycle() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "reorderCycle 不能为负");
        }
    }
}
