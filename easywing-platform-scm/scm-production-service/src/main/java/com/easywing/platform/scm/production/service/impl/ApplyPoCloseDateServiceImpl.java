package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.ApplyPoCloseDate;
import com.easywing.platform.scm.production.mapper.ApplyPoCloseDateMapper;
import com.easywing.platform.scm.production.service.ApplyPoCloseDateService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ApplyPoCloseDate 服务实现
 */
@Service
public class ApplyPoCloseDateServiceImpl
        extends ServiceImpl<ApplyPoCloseDateMapper, ApplyPoCloseDate>
        implements ApplyPoCloseDateService {

    @Override
    public boolean save(ApplyPoCloseDate entity) {
        if (!StringUtils.hasText(entity.getPoProductHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductHeadId必填");
        }
        return super.save(entity);
    }
}
