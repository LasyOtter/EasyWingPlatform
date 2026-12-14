package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.DelayApplyLine;
import com.easywing.platform.scm.production.mapper.DelayApplyLineMapper;
import com.easywing.platform.scm.production.service.DelayApplyLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 延期申请明细 服务实现
 * <p>
 * HeadId必填，DelayReason必填，NewReqStorageDate必填。
 */
@Service
public class DelayApplyLineServiceImpl
        extends ServiceImpl<DelayApplyLineMapper, DelayApplyLine>
        implements DelayApplyLineService {

    @Override
    public boolean save(DelayApplyLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "延期单头(HeadId)必填");
        if (!StringUtils.hasText(entity.getDelayReason()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "延期原因(DelayReason)必填");
        if (entity.getNewReqStorageDate() == null)
            throw new BizException(ErrorCode.MISSING_PARAMETER, "新要求入库日期(NewReqStorageDate)必填");
        return super.save(entity);
    }
}
