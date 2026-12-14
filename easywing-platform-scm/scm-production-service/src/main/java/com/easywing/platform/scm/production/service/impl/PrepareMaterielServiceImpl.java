package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.PrepareMateriel;
import com.easywing.platform.scm.production.mapper.PrepareMaterielMapper;
import com.easywing.platform.scm.production.service.PrepareMaterielService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * PrepareMateriel 服务实现
 */
@Service
public class PrepareMaterielServiceImpl
        extends ServiceImpl<PrepareMaterielMapper, PrepareMateriel>
        implements PrepareMaterielService {

    @Override
    public boolean save(PrepareMateriel entity) {
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoItemSkcId必填");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        return super.save(entity);
    }
}
