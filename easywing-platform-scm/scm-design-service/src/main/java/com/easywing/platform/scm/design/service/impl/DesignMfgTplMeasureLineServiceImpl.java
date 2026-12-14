package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.DesignMfgTplMeasureLine;
import com.easywing.platform.scm.design.mapper.DesignMfgTplMeasureLineMapper;
import com.easywing.platform.scm.design.service.DesignMfgTplMeasureLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 制造模板量法行 服务实现
 * <p>
 * 必填：headId。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignMfgTplMeasureLineServiceImpl
        extends ServiceImpl<DesignMfgTplMeasureLineMapper, DesignMfgTplMeasureLine>
        implements DesignMfgTplMeasureLineService {

    @Override
    public boolean save(DesignMfgTplMeasureLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId必填");
        return super.save(entity);
    }
}
