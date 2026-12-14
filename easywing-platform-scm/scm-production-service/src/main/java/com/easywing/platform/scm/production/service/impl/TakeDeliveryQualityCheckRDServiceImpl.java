package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.TakeDeliveryQualityCheckRD;
import com.easywing.platform.scm.production.mapper.TakeDeliveryQualityCheckRDMapper;
import com.easywing.platform.scm.production.service.TakeDeliveryQualityCheckRDService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * TakeDeliveryQualityCheckRD 服务实现
 */
@Service
public class TakeDeliveryQualityCheckRDServiceImpl
        extends ServiceImpl<TakeDeliveryQualityCheckRDMapper, TakeDeliveryQualityCheckRD>
        implements TakeDeliveryQualityCheckRDService {

    @Override
    public boolean save(TakeDeliveryQualityCheckRD entity) {
        if (!StringUtils.hasText(entity.getPdcTakeDeliveryId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PdcTakeDeliveryId必填");
        }
        if (!StringUtils.hasText(entity.getCheckUser())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "CheckUser必填");
        }
        return super.save(entity);
    }
}
