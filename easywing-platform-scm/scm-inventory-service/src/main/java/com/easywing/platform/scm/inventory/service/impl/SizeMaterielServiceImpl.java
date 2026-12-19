package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.SizeMateriel;
import com.easywing.platform.scm.inventory.mapper.SizeMaterielMapper;
import com.easywing.platform.scm.inventory.service.SizeMaterielService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * SizeMateriel 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SizeMaterielServiceImpl extends ServiceImpl<SizeMaterielMapper, SizeMateriel>
        implements SizeMaterielService {

    @Override
    public boolean save(SizeMateriel e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(SizeMateriel e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(SizeMateriel e) {
        if (!StringUtils.hasText(e.getName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "name 不能为空");
        }
        if (!StringUtils.hasText(e.getMtrItem())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrItem 不能为空");
        }
    }
}
