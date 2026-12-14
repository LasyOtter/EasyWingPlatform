package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.StorageSynToOms;
import com.easywing.platform.scm.production.mapper.StorageSynToOmsMapper;
import com.easywing.platform.scm.production.service.StorageSynToOmsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * StorageSynToOms 服务实现
 */
@Service
public class StorageSynToOmsServiceImpl
        extends ServiceImpl<StorageSynToOmsMapper, StorageSynToOms>
        implements StorageSynToOmsService {

    @Override
    public boolean save(StorageSynToOms entity) {
        if (!StringUtils.hasText(entity.getPdcStorageOrderId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "PdcStorageOrderId必填");
        }
        return super.save(entity);
    }
}
