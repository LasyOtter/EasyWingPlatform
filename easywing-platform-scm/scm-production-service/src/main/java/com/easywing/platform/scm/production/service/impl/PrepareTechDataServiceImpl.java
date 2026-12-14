package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.PrepareTechData;
import com.easywing.platform.scm.production.mapper.PrepareTechDataMapper;
import com.easywing.platform.scm.production.service.PrepareTechDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * PrepareTechData 服务实现
 */
@Service
public class PrepareTechDataServiceImpl
        extends ServiceImpl<PrepareTechDataMapper, PrepareTechData>
        implements PrepareTechDataService {

    @Override
    public boolean save(PrepareTechData entity) {
        if (!StringUtils.hasText(entity.getPoItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoItemSkcId必填");
        }
        if (!StringUtils.hasText(entity.getPoProductLineId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PoProductLineId必填");
        }
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "OrderNum必填");
        }
        return super.save(entity);
    }
}
