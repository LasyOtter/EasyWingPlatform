package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemStyleTypeData;
import com.easywing.platform.scm.design.mapper.ItemStyleTypeDataMapper;
import com.easywing.platform.scm.design.service.ItemStyleTypeDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 款式类型数据 服务实现
 * <p>
 * 必填：styleType。
 * 唯一：styleType。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemStyleTypeDataServiceImpl
        extends ServiceImpl<ItemStyleTypeDataMapper, ItemStyleTypeData>
        implements ItemStyleTypeDataService {

    @Override
    public boolean save(ItemStyleTypeData entity) {
        if (!StringUtils.hasText(entity.getStyleType()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "styleType必填");
        boolean exists = lambdaQuery().eq(ItemStyleTypeData::getStyleType, entity.getStyleType()).exists();
        if (exists) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "styleType已存在: " + entity.getStyleType());
        return super.save(entity);
    }
}
