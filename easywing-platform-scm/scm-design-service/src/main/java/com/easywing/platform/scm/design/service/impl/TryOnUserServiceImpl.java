package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.TryOnUser;
import com.easywing.platform.scm.design.mapper.TryOnUserMapper;
import com.easywing.platform.scm.design.service.TryOnUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 试穿人员 服务实现
 * <p>
 * 覆盖 save，植入试穿人员姓名必填与唯一校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class TryOnUserServiceImpl extends ServiceImpl<TryOnUserMapper, TryOnUser> implements TryOnUserService {

    @Override
    public boolean save(TryOnUser entity) {
        validateRequired(entity);
        validateUnique(entity);
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(Boolean.TRUE);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(TryOnUser entity) {
        validateUnique(entity);
        return super.updateById(entity);
    }

    private void validateRequired(TryOnUser e) {
        if (!StringUtils.hasText(e.getTryOnUser())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "试穿人员姓名(TryOnUser)必填");
        }
    }

    /** 试穿人员姓名唯一（排除自身） */
    private void validateUnique(TryOnUser e) {
        if (!StringUtils.hasText(e.getTryOnUser())) {
            return;
        }
        LambdaQueryWrapper<TryOnUser> q = new LambdaQueryWrapper<>();
        q.eq(TryOnUser::getTryOnUser, e.getTryOnUser());
        if (StringUtils.hasText(e.getId())) {
            q.ne(TryOnUser::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "试穿人员已存在: " + e.getTryOnUser());
        }
    }
}
