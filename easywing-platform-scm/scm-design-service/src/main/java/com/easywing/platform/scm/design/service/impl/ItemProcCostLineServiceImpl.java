package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProcCostLine;
import com.easywing.platform.scm.design.mapper.ItemProcCostLineMapper;
import com.easywing.platform.scm.design.service.ItemProcCostLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工序成本行 服务实现
 * <p>
 * 必填：headId。
 * 数值非负：standardTaskTime/checkTaskTime/procPrice/hourlySalaryCpt。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProcCostLineServiceImpl
        extends ServiceImpl<ItemProcCostLineMapper, ItemProcCostLine>
        implements ItemProcCostLineService {

    @Override
    public boolean save(ItemProcCostLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId必填");
        if (entity.getStandardTaskTime() != null && entity.getStandardTaskTime() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "standardTaskTime不可为负");
        if (entity.getCheckTaskTime() != null && entity.getCheckTaskTime() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "checkTaskTime不可为负");
        if (entity.getProcPrice() != null && entity.getProcPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "procPrice不可为负");
        if (entity.getHourlySalaryCpt() != null && entity.getHourlySalaryCpt() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "hourlySalaryCpt不可为负");
        return super.save(entity);
    }
}
