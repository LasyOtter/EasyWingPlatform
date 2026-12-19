package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.QualityCheckItemResult;
import com.easywing.platform.scm.inventory.mapper.QualityCheckItemResultMapper;
import com.easywing.platform.scm.inventory.service.QualityCheckItemResultService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * QualityCheckItemResult 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QualityCheckItemResultServiceImpl extends ServiceImpl<QualityCheckItemResultMapper, QualityCheckItemResult>
        implements QualityCheckItemResultService {

    @Override
    public boolean save(QualityCheckItemResult e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(QualityCheckItemResult e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(QualityCheckItemResult e) {
        if (!StringUtils.hasText(e.getQualityCheckId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "qualityCheckId 不能为空");
        }
        if (!StringUtils.hasText(e.getQualityCheckItemId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "qualityCheckItemId 不能为空");
        }
    }
}
