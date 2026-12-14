package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.MtrOutCheck;
import com.easywing.platform.scm.production.mapper.MtrOutCheckMapper;
import com.easywing.platform.scm.production.service.MtrOutCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MtrOutCheck 服务实现
 */
@Service
public class MtrOutCheckServiceImpl
        extends ServiceImpl<MtrOutCheckMapper, MtrOutCheck>
        implements MtrOutCheckService {

    @Override
    public boolean save(MtrOutCheck entity) {
        if (!StringUtils.hasText(entity.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "DsId必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "MtrCodeId必填");
        }
        return super.save(entity);
    }
}
