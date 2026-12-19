package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.InvTransferLine;
import com.easywing.platform.scm.inventory.mapper.InvTransferLineMapper;
import com.easywing.platform.scm.inventory.service.InvTransferLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 调拨明细 服务实现
 * <p>
 * 覆盖 save，植入调拨单头/物料必填与调拨数量校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class InvTransferLineServiceImpl extends ServiceImpl<InvTransferLineMapper, InvTransferLine>
        implements InvTransferLineService {

    @Override
    public boolean save(InvTransferLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "调拨单头(HeadId)必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        Double qty = entity.getTransferQty();
        if (qty != null && qty <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "调拨数量必须大于 0");
        }
        return super.save(entity);
    }
}
