package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielLine;
import com.easywing.platform.scm.purchase.mapper.ApplyMaterielLineMapper;
import com.easywing.platform.scm.purchase.service.ApplyMaterielLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 采购申请明细 服务实现
 * <p>
 * 覆盖 save，植入申请单头必填与数量校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ApplyMaterielLineServiceImpl extends ServiceImpl<ApplyMaterielLineMapper, ApplyMaterielLine>
        implements ApplyMaterielLineService {

    @Override
    public boolean save(ApplyMaterielLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "申请单头(HeadId)必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (entity.getReqQty() != null && entity.getReqQty() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "申请数量必须大于 0");
        }
        return super.save(entity);
    }
}
