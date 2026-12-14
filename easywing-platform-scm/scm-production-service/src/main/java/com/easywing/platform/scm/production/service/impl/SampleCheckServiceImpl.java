package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.SampleCheck;
import com.easywing.platform.scm.production.mapper.SampleCheckMapper;
import com.easywing.platform.scm.production.service.SampleCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * SampleCheck 服务实现
 */
@Service
public class SampleCheckServiceImpl
        extends ServiceImpl<SampleCheckMapper, SampleCheck>
        implements SampleCheckService {

    @Override
    public boolean save(SampleCheck entity) {
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoItemSkcId必填");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        return super.save(entity);
    }
}
