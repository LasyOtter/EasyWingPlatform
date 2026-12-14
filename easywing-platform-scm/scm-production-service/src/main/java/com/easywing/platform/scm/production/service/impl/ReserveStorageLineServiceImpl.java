package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.ReserveStorageLine;
import com.easywing.platform.scm.production.mapper.ReserveStorageLineMapper;
import com.easywing.platform.scm.production.service.ReserveStorageLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预留入库明细 服务实现
 * <p>
 * HeadId 必填，ReserveQty > 0。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ReserveStorageLineServiceImpl
        extends ServiceImpl<ReserveStorageLineMapper, ReserveStorageLine>
        implements ReserveStorageLineService {

    @Override
    public boolean save(ReserveStorageLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "预留入库单头(HeadId)必填");
        }
        if (entity.getReserveQty() == null || entity.getReserveQty() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "预留数量(ReserveQty)必须大于0");
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(ReserveStorageLine entity) {
        if (entity.getReserveQty() != null && entity.getReserveQty() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "预留数量(ReserveQty)必须大于0");
        }
        return super.updateById(entity);
    }
}
