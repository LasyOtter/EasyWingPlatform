package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.SaleCategory;
import com.easywing.platform.scm.base.mapper.SaleCategoryMapper;
import com.easywing.platform.scm.base.service.SaleCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * SaleCategory 服务实现
 * <p>
 * 覆盖 CRUD，植入销售分类编码唯一校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SaleCategoryServiceImpl extends ServiceImpl<SaleCategoryMapper, SaleCategory>
        implements SaleCategoryService {

    @Override
    public boolean save(SaleCategory entity) {
        validateCode(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(SaleCategory entity) {
        validateCode(entity);
        return super.updateById(entity);
    }

    /** 编码唯一（排除自身） */
    private void validateCode(SaleCategory e) {
        if (!StringUtils.hasText(e.getCode())) {
            return;
        }
        LambdaQueryWrapper<SaleCategory> q = new LambdaQueryWrapper<>();
        q.eq(SaleCategory::getCode, e.getCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(SaleCategory::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "销售分类编码已存在: " + e.getCode());
        }
    }
}
