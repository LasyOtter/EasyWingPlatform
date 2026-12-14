package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.MarkupApplyHeader;
import com.easywing.platform.scm.production.mapper.MarkupApplyHeaderMapper;
import com.easywing.platform.scm.production.service.MarkupApplyHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MarkupApplyHeader 服务实现
 */
@Service
public class MarkupApplyHeaderServiceImpl
        extends ServiceImpl<MarkupApplyHeaderMapper, MarkupApplyHeader>
        implements MarkupApplyHeaderService {

    @Override
    public boolean save(MarkupApplyHeader entity) {
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoItemSkcId必填");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        return super.save(entity);
    }
}
