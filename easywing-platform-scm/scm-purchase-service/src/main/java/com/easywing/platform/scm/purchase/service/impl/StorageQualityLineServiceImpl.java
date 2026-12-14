package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.StorageQualityLine;
import com.easywing.platform.scm.purchase.mapper.StorageQualityLineMapper;
import com.easywing.platform.scm.purchase.service.StorageQualityLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 入库质检行 服务实现（Task 52）
 * <p>
 * HeadId/MtrCodeId必填，StorageQty/UnitPrice非负。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageQualityLineServiceImpl
        extends ServiceImpl<StorageQualityLineMapper, StorageQualityLine>
        implements StorageQualityLineService {

    @Override
    public boolean save(StorageQualityLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "质检单(HeadId)必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (entity.getStorageQty() != null && entity.getStorageQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "入库数量(StorageQty)不可为负");
        }
        if (entity.getUnitPrice() != null && entity.getUnitPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "单价(UnitPrice)不可为负");
        }
        return super.save(entity);
    }
}
