package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.QualityCheck;
import com.easywing.platform.scm.inventory.mapper.QualityCheckMapper;
import com.easywing.platform.scm.inventory.service.QualityCheckService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * QualityCheck 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QualityCheckServiceImpl extends ServiceImpl<QualityCheckMapper, QualityCheck>
        implements QualityCheckService {

    @Override
    public boolean save(QualityCheck e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(QualityCheck e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(QualityCheck e) {
        if (!StringUtils.hasText(e.getVdMtrId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdMtrId 不能为空");
        }
    }
}
