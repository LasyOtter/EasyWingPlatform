package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.MarkupApplyLine;
import com.easywing.platform.scm.production.mapper.MarkupApplyLineMapper;
import com.easywing.platform.scm.production.service.MarkupApplyLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 加价申请明细 服务实现
 * <p>
 * HeadId必填，OldPrice/NewPrice不可为负。
 */
@Service
public class MarkupApplyLineServiceImpl
        extends ServiceImpl<MarkupApplyLineMapper, MarkupApplyLine>
        implements MarkupApplyLineService {

    @Override
    public boolean save(MarkupApplyLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "HeadId必填");
        if (entity.getOldPrice() != null && entity.getOldPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "原价(OldPrice)不可为负");
        if (entity.getNewPrice() != null && entity.getNewPrice() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "新价(NewPrice)不可为负");
        return super.save(entity);
    }
}
