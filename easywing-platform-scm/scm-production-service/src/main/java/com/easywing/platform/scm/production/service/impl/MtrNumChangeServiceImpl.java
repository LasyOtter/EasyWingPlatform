package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.MtrNumChange;
import com.easywing.platform.scm.production.mapper.MtrNumChangeMapper;
import com.easywing.platform.scm.production.service.MtrNumChangeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MtrNumChange 服务实现
 */
@Service
public class MtrNumChangeServiceImpl
        extends ServiceImpl<MtrNumChangeMapper, MtrNumChange>
        implements MtrNumChangeService {

    @Override
    public boolean save(MtrNumChange entity) {
        if (!StringUtils.hasText(entity.getCostAccountHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "CostAccountHeadId必填");
        }
        if (!StringUtils.hasText(entity.getCostAccountLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "CostAccountLineId必填");
        }
        return super.save(entity);
    }
}
