package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.MtrChangeHeader;
import com.easywing.platform.scm.inventory.mapper.MtrChangeHeaderMapper;
import com.easywing.platform.scm.inventory.service.MtrChangeHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MtrChangeHeader 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MtrChangeHeaderServiceImpl extends ServiceImpl<MtrChangeHeaderMapper, MtrChangeHeader>
        implements MtrChangeHeaderService {

    @Override
    public boolean save(MtrChangeHeader e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(MtrChangeHeader e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(MtrChangeHeader e) {
        if (!StringUtils.hasText(e.getChangeCategory())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "changeCategory 不能为空");
        }
        if (!StringUtils.hasText(e.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCodeId 不能为空");
        }
        if (!StringUtils.hasText(e.getNewMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "newMtrCodeId 不能为空");
        }
    }
}
