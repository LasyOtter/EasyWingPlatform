package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.PreparePaperMarker;
import com.easywing.platform.scm.production.mapper.PreparePaperMarkerMapper;
import com.easywing.platform.scm.production.service.PreparePaperMarkerService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * PreparePaperMarker 服务实现
 */
@Service
public class PreparePaperMarkerServiceImpl
        extends ServiceImpl<PreparePaperMarkerMapper, PreparePaperMarker>
        implements PreparePaperMarkerService {

    @Override
    public boolean save(PreparePaperMarker entity) {
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoItemSkcId必填");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        return super.save(entity);
    }
}
