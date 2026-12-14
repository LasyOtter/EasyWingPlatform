package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DesignMfgTplHeader;
import com.easywing.platform.scm.design.mapper.DesignMfgTplHeaderMapper;
import com.easywing.platform.scm.design.service.DesignMfgTplHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 制造模板 服务实现
 * <p>
 * 必填：name/code。
 * 唯一：code。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignMfgTplHeaderServiceImpl
        extends ServiceImpl<DesignMfgTplHeaderMapper, DesignMfgTplHeader>
        implements DesignMfgTplHeaderService {

    @Override
    public boolean save(DesignMfgTplHeader entity) {
        if (!StringUtils.hasText(entity.getName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "name必填");
        if (!StringUtils.hasText(entity.getCode()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "code必填");
        boolean exists = lambdaQuery().eq(DesignMfgTplHeader::getCode, entity.getCode()).exists();
        if (exists) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "code已存在: " + entity.getCode());
        return super.save(entity);
    }
}
