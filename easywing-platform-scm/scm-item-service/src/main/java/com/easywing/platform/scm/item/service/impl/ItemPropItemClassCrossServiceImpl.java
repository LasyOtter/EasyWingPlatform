package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemPropItemClassCross;
import com.easywing.platform.scm.item.mapper.ItemPropItemClassCrossMapper;
import com.easywing.platform.scm.item.service.ItemPropItemClassCrossService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ItemPropItemClassCross 服务实现
 * <p>
 * 覆盖 CRUD，植入「同一分类下属性不可重复关联」校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPropItemClassCrossServiceImpl extends ServiceImpl<ItemPropItemClassCrossMapper, ItemPropItemClassCross>
        implements ItemPropItemClassCrossService {

    @Override
    public boolean save(ItemPropItemClassCross entity) {
        validateUnique(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemPropItemClassCross entity) {
        validateUnique(entity);
        return super.updateById(entity);
    }

    /** 同一分类下同一属性不可重复关联 */
    private void validateUnique(ItemPropItemClassCross e) {
        if (!StringUtils.hasText(e.getItemClass()) || !StringUtils.hasText(e.getItemPropId())) {
            return;
        }
        LambdaQueryWrapper<ItemPropItemClassCross> q = new LambdaQueryWrapper<>();
        q.eq(ItemPropItemClassCross::getItemClass, e.getItemClass())
                .eq(ItemPropItemClassCross::getItemPropId, e.getItemPropId());
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemPropItemClassCross::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该分类下属性已关联: " + e.getItemPropName());
        }
    }
}
