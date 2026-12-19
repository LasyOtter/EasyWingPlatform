package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.PackAccessoryHeader;
import com.easywing.platform.scm.inventory.mapper.PackAccessoryHeaderMapper;
import com.easywing.platform.scm.inventory.service.PackAccessoryHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * PackAccessoryHeader 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PackAccessoryHeaderServiceImpl extends ServiceImpl<PackAccessoryHeaderMapper, PackAccessoryHeader>
        implements PackAccessoryHeaderService {

    @Override
    public boolean save(PackAccessoryHeader e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(PackAccessoryHeader e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(PackAccessoryHeader e) {
        if (!StringUtils.hasText(e.getName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "name 不能为空");
        }
        if (!StringUtils.hasText(e.getCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "code 不能为空");
        }
        if (lambdaQuery()
                .eq(PackAccessoryHeader::getCode, e.getCode())
                .ne(e.getHeadId() != null, PackAccessoryHeader::getHeadId, e.getHeadId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "code 已存在");
        }
    }
}
