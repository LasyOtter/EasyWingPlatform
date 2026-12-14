package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemTailorTech;
import com.easywing.platform.scm.design.mapper.ItemTailorTechMapper;
import com.easywing.platform.scm.design.service.ItemTailorTechService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 裁剪工艺 服务实现
 * <p>
 * 必填：techName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemTailorTechServiceImpl
        extends ServiceImpl<ItemTailorTechMapper, ItemTailorTech>
        implements ItemTailorTechService {

    @Override
    public boolean save(ItemTailorTech entity) {
        if (!StringUtils.hasText(entity.getTechName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "techName必填");
        return super.save(entity);
    }
}
