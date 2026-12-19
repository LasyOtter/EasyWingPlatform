package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.MtrCodeSafeInv;
import com.easywing.platform.scm.inventory.mapper.MtrCodeSafeInvMapper;
import com.easywing.platform.scm.inventory.service.MtrCodeSafeInvService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 安全库存 服务实现
 * <p>
 * 覆盖 save，植入物料编码必填与安全库存非负校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrCodeSafeInvServiceImpl extends ServiceImpl<MtrCodeSafeInvMapper, MtrCodeSafeInv>
        implements MtrCodeSafeInvService {

    @Override
    public boolean save(MtrCodeSafeInv entity) {
        validate(entity);
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(Boolean.TRUE);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(MtrCodeSafeInv entity) {
        validate(entity);
        return super.updateById(entity);
    }

    private void validate(MtrCodeSafeInv e) {
        if (!StringUtils.hasText(e.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (e.getSafeInvQty() != null && e.getSafeInvQty() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "安全库存不可为负");
        }
    }
}
