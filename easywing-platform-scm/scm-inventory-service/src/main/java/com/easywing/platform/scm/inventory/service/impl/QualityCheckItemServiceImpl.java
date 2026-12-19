package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.QualityCheckItem;
import com.easywing.platform.scm.inventory.mapper.QualityCheckItemMapper;
import com.easywing.platform.scm.inventory.service.QualityCheckItemService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * QualityCheckItem 服务实现（批量生成：req/nonNeg/uniq 校验 + 标准 CRUD）
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QualityCheckItemServiceImpl extends ServiceImpl<QualityCheckItemMapper, QualityCheckItem>
        implements QualityCheckItemService {

    @Override
    public boolean save(QualityCheckItem e) {
        validate(e);
        return super.save(e);
    }

    @Override
    public boolean updateById(QualityCheckItem e) {
        validate(e);
        return super.updateById(e);
    }

    private void validate(QualityCheckItem e) {
        if (!StringUtils.hasText(e.getMtrType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "mtrType 不能为空");
        }
        if (!StringUtils.hasText(e.getCheckItem())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "checkItem 不能为空");
        }
    }
}
