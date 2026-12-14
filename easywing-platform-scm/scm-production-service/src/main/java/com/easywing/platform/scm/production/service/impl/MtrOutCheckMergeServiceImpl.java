package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.MtrOutCheckMerge;
import com.easywing.platform.scm.production.mapper.MtrOutCheckMergeMapper;
import com.easywing.platform.scm.production.service.MtrOutCheckMergeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MtrOutCheckMerge 服务实现
 */
@Service
public class MtrOutCheckMergeServiceImpl
        extends ServiceImpl<MtrOutCheckMergeMapper, MtrOutCheckMerge>
        implements MtrOutCheckMergeService {

    @Override
    public boolean save(MtrOutCheckMerge entity) {
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "MtrCodeId必填");
        }
        return super.save(entity);
    }
}
