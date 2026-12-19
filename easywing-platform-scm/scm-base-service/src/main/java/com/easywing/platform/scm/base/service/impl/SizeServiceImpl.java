package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.Size;
import com.easywing.platform.scm.base.mapper.SizeMapper;
import com.easywing.platform.scm.base.service.SizeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 尺码字典 服务实现
 * <p>
 * 覆盖 CRUD，植入尺码编码唯一校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SizeServiceImpl extends ServiceImpl<SizeMapper, Size> implements SizeService {

    @Override
    public boolean save(Size entity) {
        validateSizeCode(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(Size entity) {
        validateSizeCode(entity);
        return super.updateById(entity);
    }

    /** 尺码编码唯一（排除自身） */
    private void validateSizeCode(Size e) {
        if (!StringUtils.hasText(e.getSizeCode())) {
            return;
        }
        LambdaQueryWrapper<Size> q = new LambdaQueryWrapper<>();
        q.eq(Size::getSizeCode, e.getSizeCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(Size::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "尺码编码已存在: " + e.getSizeCode());
        }
    }
}
