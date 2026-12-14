package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.ApplyStorageDate;
import com.easywing.platform.scm.production.mapper.ApplyStorageDateMapper;
import com.easywing.platform.scm.production.service.ApplyStorageDateService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ApplyStorageDate 服务实现
 */
@Service
public class ApplyStorageDateServiceImpl
        extends ServiceImpl<ApplyStorageDateMapper, ApplyStorageDate>
        implements ApplyStorageDateService {

    @Override
    public boolean save(ApplyStorageDate entity) {
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        return super.save(entity);
    }
}
