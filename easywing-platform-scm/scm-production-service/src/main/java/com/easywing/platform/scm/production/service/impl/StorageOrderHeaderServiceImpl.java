package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.StorageOrderHeader;
import com.easywing.platform.scm.production.mapper.StorageOrderHeaderMapper;
import com.easywing.platform.scm.production.service.StorageOrderHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 入库单 服务实现
 * <p>
 * 覆盖 save/updateById：OrderNum 唯一 + StorageCategory 必填。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageOrderHeaderServiceImpl
        extends ServiceImpl<StorageOrderHeaderMapper, StorageOrderHeader>
        implements StorageOrderHeaderService {

    @Override
    public boolean save(StorageOrderHeader entity) {
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "入库单号(OrderNum)必填");
        }
        if (!StringUtils.hasText(entity.getStorageCategory())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "入库类型(StorageCategory)必填");
        }
        boolean exists = lambdaQuery()
                .eq(StorageOrderHeader::getOrderNum, entity.getOrderNum())
                .exists();
        if (exists) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "入库单号已存在: " + entity.getOrderNum());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageOrderHeader entity) {
        if (StringUtils.hasText(entity.getOrderNum())) {
            boolean exists = lambdaQuery()
                    .eq(StorageOrderHeader::getOrderNum, entity.getOrderNum())
                    .ne(StorageOrderHeader::getHeadId, entity.getHeadId())
                    .exists();
            if (exists) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        "入库单号已存在: " + entity.getOrderNum());
            }
        }
        return super.updateById(entity);
    }
}
