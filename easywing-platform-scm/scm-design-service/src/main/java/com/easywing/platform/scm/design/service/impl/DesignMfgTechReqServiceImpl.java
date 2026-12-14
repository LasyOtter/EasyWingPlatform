package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DesignMfgTechReq;
import com.easywing.platform.scm.design.mapper.DesignMfgTechReqMapper;
import com.easywing.platform.scm.design.service.DesignMfgTechReqService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 制造工艺要求 服务实现
 * <p>
 * 必填：dsId。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignMfgTechReqServiceImpl
        extends ServiceImpl<DesignMfgTechReqMapper, DesignMfgTechReq>
        implements DesignMfgTechReqService {

    @Override
    public boolean save(DesignMfgTechReq entity) {
        if (!StringUtils.hasText(entity.getDsId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        return super.save(entity);
    }
}
