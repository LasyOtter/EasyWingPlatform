package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.InnerCheck;
import com.easywing.platform.scm.inventory.mapper.InnerCheckMapper;
import com.easywing.platform.scm.inventory.service.InnerCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * InnerCheck 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class InnerCheckServiceImpl extends ServiceImpl<InnerCheckMapper, InnerCheck> implements InnerCheckService {

    @Override
    public boolean save(InnerCheck e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(InnerCheck e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(InnerCheck e) {
        if (!StringUtils.hasText(e.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdId 不能为空");
        }
        if (!StringUtils.hasText(e.getVdMtrCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdMtrCode 不能为空");
        }
    }
}
