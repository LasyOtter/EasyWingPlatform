package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.Exception;
import com.easywing.platform.scm.production.mapper.ExceptionMapper;
import com.easywing.platform.scm.production.service.ExceptionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Exception 服务实现
 */
@Service
public class ExceptionServiceImpl
        extends ServiceImpl<ExceptionMapper, Exception>
        implements ExceptionService {

    @Override
    public boolean save(Exception entity) {
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        if (!StringUtils.hasText(entity.getExceptionType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "ExceptionType必填");
        }
        if (!StringUtils.hasText(entity.getExceptionDesc())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "ExceptionDesc必填");
        }
        return super.save(entity);
    }
}
