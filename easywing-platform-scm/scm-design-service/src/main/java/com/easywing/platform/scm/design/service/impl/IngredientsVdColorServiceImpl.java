package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.IngredientsVdColor;
import com.easywing.platform.scm.design.mapper.IngredientsVdColorMapper;
import com.easywing.platform.scm.design.service.IngredientsVdColorService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 配料供应商颜色 服务实现
 * <p>
 * 必填：dsId/vdColorName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class IngredientsVdColorServiceImpl
        extends ServiceImpl<IngredientsVdColorMapper, IngredientsVdColor>
        implements IngredientsVdColorService {

    @Override
    public boolean save(IngredientsVdColor entity) {
        if (!StringUtils.hasText(entity.getDsId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        if (!StringUtils.hasText(entity.getVdColorName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "vdColorName必填");
        return super.save(entity);
    }
}
