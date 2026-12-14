package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemSecTech;
import com.easywing.platform.scm.design.mapper.ItemSecTechMapper;
import com.easywing.platform.scm.design.service.ItemSecTechService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 二次工艺 服务实现
 * <p>
 * 必填：techName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemSecTechServiceImpl
        extends ServiceImpl<ItemSecTechMapper, ItemSecTech>
        implements ItemSecTechService {

    @Override
    public boolean save(ItemSecTech entity) {
        if (!StringUtils.hasText(entity.getTechName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "techName必填");
        return super.save(entity);
    }
}
