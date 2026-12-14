package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.TakeMtrOutLine;
import com.easywing.platform.scm.inventory.mapper.TakeMtrOutLineMapper;
import com.easywing.platform.scm.inventory.service.TakeMtrOutLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 出库明细 服务实现
 * <p>
 * 覆盖 save，植入出库单头/物料必填与出库数量校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TakeMtrOutLineServiceImpl extends ServiceImpl<TakeMtrOutLineMapper, TakeMtrOutLine>
        implements TakeMtrOutLineService {

    @Override
    public boolean save(TakeMtrOutLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "出库单头(HeadId)必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        Double qty = entity.getTakeOutQty();
        if (qty != null && qty <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "出库数量必须大于 0");
        }
        return super.save(entity);
    }
}
