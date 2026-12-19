package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Materiel;
import com.easywing.platform.scm.inventory.mapper.MaterielMapper;
import com.easywing.platform.scm.inventory.service.MaterielService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Materiel 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MaterielServiceImpl extends ServiceImpl<MaterielMapper, Materiel> implements MaterielService {

    @Override
    public boolean save(Materiel e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(Materiel e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(Materiel e) {
        if (!StringUtils.hasText(e.getMtrCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrCode 不能为空");
        }
        if (!StringUtils.hasText(e.getMtrName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrName 不能为空");
        }
        if (e.getGPerMeter() != null && e.getGPerMeter() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "gPerMeter 不能为负");
        }
        if (e.getMtrWidth() != null && e.getMtrWidth() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mtrWidth 不能为负");
        }
        if (e.getDefaultWastage() != null && e.getDefaultWastage() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "defaultWastage 不能为负");
        }
        if (e.getShrinkLatitude() != null && e.getShrinkLatitude() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "shrinkLatitude 不能为负");
        }
        if (e.getShrinkLongitude() != null && e.getShrinkLongitude() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "shrinkLongitude 不能为负");
        }
        if (e.getMeterPerKg() != null && e.getMeterPerKg() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "meterPerKg 不能为负");
        }
        if (lambdaQuery()
                .eq(Materiel::getMtrCode, e.getMtrCode())
                .ne(e.getId() != null, Materiel::getId, e.getId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "mtrCode 已存在");
        }
    }
}
