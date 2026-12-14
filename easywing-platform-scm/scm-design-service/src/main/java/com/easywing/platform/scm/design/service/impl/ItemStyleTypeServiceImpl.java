package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemStyleType;
import com.easywing.platform.scm.design.mapper.ItemStyleTypeMapper;
import com.easywing.platform.scm.design.service.ItemStyleTypeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 款式类型 服务实现
 * <p>
 * 必填：styleName1。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemStyleTypeServiceImpl
        extends ServiceImpl<ItemStyleTypeMapper, ItemStyleType>
        implements ItemStyleTypeService {

    @Override
    public boolean save(ItemStyleType entity) {
        if (!StringUtils.hasText(entity.getStyleName1()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "styleName1必填");
        return super.save(entity);
    }
}
