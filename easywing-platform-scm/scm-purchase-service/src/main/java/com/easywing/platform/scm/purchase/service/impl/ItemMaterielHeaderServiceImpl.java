package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemMaterielHeader;
import com.easywing.platform.scm.purchase.mapper.ItemMaterielHeaderMapper;
import com.easywing.platform.scm.purchase.service.ItemMaterielHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 物料需求头 服务实现
 * <p>
 * 必填：orderNum。
 * 唯一：orderNum。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemMaterielHeaderServiceImpl
        extends ServiceImpl<ItemMaterielHeaderMapper, ItemMaterielHeader>
        implements ItemMaterielHeaderService {

    @Override
    public boolean save(ItemMaterielHeader entity) {
        if (!StringUtils.hasText(entity.getOrderNum()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "orderNum必填");
        boolean exists = lambdaQuery().eq(ItemMaterielHeader::getOrderNum, entity.getOrderNum()).exists();
        if (exists) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "orderNum已存在: " + entity.getOrderNum());
        return super.save(entity);
    }
}
