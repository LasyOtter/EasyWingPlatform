package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemProp;
import com.easywing.platform.scm.item.entity.ItemPropItemClassCross;
import com.easywing.platform.scm.item.mapper.ItemPropItemClassCrossMapper;
import com.easywing.platform.scm.item.mapper.ItemPropMapper;
import com.easywing.platform.scm.item.service.ItemPropService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ItemProp 服务实现（Task 40 商品属性管理）
 * <p>
 * 必填：propName；唯一：propCode（排除自身）；
 * 启停状态机（停用校验仍被 DS_ItemPropItemClassCross 关联引用则禁止）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPropServiceImpl extends ServiceImpl<ItemPropMapper, ItemProp> implements ItemPropService {

    private final ItemPropItemClassCrossMapper crossMapper;

    public ItemPropServiceImpl(ItemPropItemClassCrossMapper crossMapper) {
        this.crossMapper = crossMapper;
    }

    @Override
    public boolean save(ItemProp entity) {
        if (!StringUtils.hasText(entity.getPropName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "属性名称必填");
        }
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(true);
        }
        validatePropCode(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemProp entity) {
        if (StringUtils.hasText(entity.getPropName()) && entity.getPropName().isBlank()) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "属性名称不可为空");
        }
        validatePropCode(entity);
        return super.updateById(entity);
    }

    @Override
    public void setEnabled(String id, boolean enabled) {
        ItemProp exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "属性项不存在: " + id);
        }
        if (!enabled) {
            // 停用校验：仍被分类关联引用（DS_ItemPropItemClassCross.ItemPropId）禁止停用
            Long ref = crossMapper.selectCount(new LambdaQueryWrapper<ItemPropItemClassCross>()
                    .eq(ItemPropItemClassCross::getItemPropId, id));
            if (ref != null && ref > 0) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED,
                        "属性仍被分类关联引用，禁止停用: " + exist.getPropName());
            }
        }
        lambdaUpdate().eq(ItemProp::getId, id)
                .set(ItemProp::getIsEnabled, enabled)
                .update();
    }

    /** 属性编码唯一（排除自身） */
    private void validatePropCode(ItemProp e) {
        if (!StringUtils.hasText(e.getPropCode())) {
            return;
        }
        LambdaQueryWrapper<ItemProp> q = new LambdaQueryWrapper<>();
        q.eq(ItemProp::getPropCode, e.getPropCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemProp::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "属性编码已存在: " + e.getPropCode());
        }
    }
}
