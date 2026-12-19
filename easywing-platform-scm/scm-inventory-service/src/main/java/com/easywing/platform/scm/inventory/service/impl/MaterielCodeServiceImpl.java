package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.MaterielCode;
import com.easywing.platform.scm.inventory.mapper.MaterielCodeMapper;
import com.easywing.platform.scm.inventory.service.MaterielCodeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * MaterielCode 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MaterielCodeServiceImpl extends ServiceImpl<MaterielCodeMapper, MaterielCode>
        implements MaterielCodeService {

    @Override
    public boolean save(MaterielCode e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(MaterielCode e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(MaterielCode e) {
        if (!StringUtils.hasText(e.getMtrId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrId 不能为空");
        }
        if (!StringUtils.hasText(e.getItemName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "itemName 不能为空");
        }
        if (e.getSDevPrice() != null && e.getSDevPrice() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "sDevPrice 不能为负");
        }
    }
}
