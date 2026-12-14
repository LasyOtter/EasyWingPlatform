package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemPartData;
import com.easywing.platform.scm.design.mapper.ItemPartDataMapper;
import com.easywing.platform.scm.design.service.ItemPartDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 部件数据 服务实现
 * <p>
 * 必填：partName/partCode。
 * 唯一：partCode。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPartDataServiceImpl
        extends ServiceImpl<ItemPartDataMapper, ItemPartData>
        implements ItemPartDataService {

    @Override
    public boolean save(ItemPartData entity) {
        if (!StringUtils.hasText(entity.getPartName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "partName必填");
        if (!StringUtils.hasText(entity.getPartCode()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "partCode必填");
        boolean exists = lambdaQuery().eq(ItemPartData::getPartCode, entity.getPartCode()).exists();
        if (exists) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "partCode已存在: " + entity.getPartCode());
        return super.save(entity);
    }
}
