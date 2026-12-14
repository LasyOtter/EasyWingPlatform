package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProcGrade;
import com.easywing.platform.scm.design.mapper.ItemProcGradeMapper;
import com.easywing.platform.scm.design.service.ItemProcGradeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工序等级 服务实现（Task 32 工艺管理）
 * <p>
 * 必填：procGrade；唯一：procGrade（新增/更新均排除自身）；数值非负：hourlySalary。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProcGradeServiceImpl
        extends ServiceImpl<ItemProcGradeMapper, ItemProcGrade>
        implements ItemProcGradeService {

    @Override
    public boolean save(ItemProcGrade entity) {
        if (!StringUtils.hasText(entity.getProcGrade()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "procGrade必填");
        validateGradeUnique(entity.getProcGrade(), null);
        if (entity.getHourlySalary() != null && entity.getHourlySalary() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "hourlySalary不可为负");
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemProcGrade entity) {
        if (StringUtils.hasText(entity.getProcGrade())) {
            if (entity.getProcGrade().isBlank())
                throw new BizException(ErrorCode.MISSING_PARAMETER, "procGrade不可为空");
            validateGradeUnique(entity.getProcGrade(), entity.getId());
        }
        if (entity.getHourlySalary() != null && entity.getHourlySalary() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "hourlySalary不可为负");
        return super.updateById(entity);
    }

    /** 工序等级名称唯一（排除自身） */
    private void validateGradeUnique(String procGrade, String selfId) {
        boolean exists = lambdaQuery()
                .eq(ItemProcGrade::getProcGrade, procGrade)
                .ne(selfId != null, ItemProcGrade::getId, selfId)
                .exists();
        if (exists) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                "procGrade已存在: " + procGrade);
    }
}
