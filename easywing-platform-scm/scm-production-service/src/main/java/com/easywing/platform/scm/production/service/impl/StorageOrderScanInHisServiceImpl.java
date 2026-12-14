package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.StorageOrderScanInHis;
import com.easywing.platform.scm.production.mapper.StorageOrderScanInHisMapper;
import com.easywing.platform.scm.production.service.StorageOrderScanInHisService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * StorageOrderScanInHis 服务实现
 */
@Service
public class StorageOrderScanInHisServiceImpl
        extends ServiceImpl<StorageOrderScanInHisMapper, StorageOrderScanInHis>
        implements StorageOrderScanInHisService {

    @Override
    public boolean save(StorageOrderScanInHis entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "HeadId必填");
        }
        return super.save(entity);
    }
}
