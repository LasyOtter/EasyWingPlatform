package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.MaterielLine;
import com.easywing.platform.scm.purchase.mapper.MaterielLineMapper;
import com.easywing.platform.scm.purchase.service.MaterielLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MaterielLine 服务实现
 * <p>
 * 覆盖 save，植入订单头与物料必填、需求数量校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MaterielLineServiceImpl extends ServiceImpl<MaterielLineMapper, MaterielLine>
        implements MaterielLineService {

    @Override
    public boolean save(MaterielLine entity) {
        if (!StringUtils.hasText(entity.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "订单头(HeadId)必填");
        }
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (entity.getReqQty() != null && entity.getReqQty() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "需求数量必须大于 0");
        }
        return super.save(entity);
    }
}
