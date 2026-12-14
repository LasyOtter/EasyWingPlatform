package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.ReserveStorageHeader;
import com.easywing.platform.scm.production.mapper.ReserveStorageHeaderMapper;
import com.easywing.platform.scm.production.service.ReserveStorageHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预留入库单 服务实现
 * <p>
 * OrderNum 唯一必填。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ReserveStorageHeaderServiceImpl
        extends ServiceImpl<ReserveStorageHeaderMapper, ReserveStorageHeader>
        implements ReserveStorageHeaderService {

    @Override
    public boolean save(ReserveStorageHeader entity) {
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "预留入库单号(OrderNum)必填");
        }
        boolean exists = lambdaQuery()
                .eq(ReserveStorageHeader::getOrderNum, entity.getOrderNum())
                .exists();
        if (exists) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "预留入库单号已存在: " + entity.getOrderNum());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(ReserveStorageHeader entity) {
        if (StringUtils.hasText(entity.getOrderNum())) {
            boolean exists = lambdaQuery()
                    .eq(ReserveStorageHeader::getOrderNum, entity.getOrderNum())
                    .ne(ReserveStorageHeader::getHeadId, entity.getHeadId())
                    .exists();
            if (exists) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        "预留入库单号已存在: " + entity.getOrderNum());
            }
        }
        return super.updateById(entity);
    }
}
