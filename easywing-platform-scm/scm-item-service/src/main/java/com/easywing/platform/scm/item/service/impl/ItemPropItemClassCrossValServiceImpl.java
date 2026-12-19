package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemPropItemClassCrossVal;
import com.easywing.platform.scm.item.mapper.ItemPropItemClassCrossValMapper;
import com.easywing.platform.scm.item.service.ItemPropItemClassCrossValService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ItemPropItemClassCrossVal 服务实现（Task 40 商品属性管理）
 * <p>
 * 属性值必填；同一分组（ItemPropItemClassCrossId）内属性值唯一（排除自身）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPropItemClassCrossValServiceImpl
        extends ServiceImpl<ItemPropItemClassCrossValMapper, ItemPropItemClassCrossVal>
        implements ItemPropItemClassCrossValService {

    @Override
    public boolean save(ItemPropItemClassCrossVal entity) {
        validatePropValue(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemPropItemClassCrossVal entity) {
        validatePropValue(entity);
        return super.updateById(entity);
    }

    /** 属性值必填 + 同分组内唯一 */
    private void validatePropValue(ItemPropItemClassCrossVal e) {
        if (!StringUtils.hasText(e.getPropValue())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "属性值必填");
        }
        if (!StringUtils.hasText(e.getItemPropItemClassCrossId())) {
            return;
        }
        LambdaQueryWrapper<ItemPropItemClassCrossVal> q = new LambdaQueryWrapper<>();
        q.eq(ItemPropItemClassCrossVal::getItemPropItemClassCrossId, e.getItemPropItemClassCrossId())
                .eq(ItemPropItemClassCrossVal::getPropValue, e.getPropValue());
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemPropItemClassCrossVal::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该属性分组内属性值已存在: " + e.getPropValue());
        }
    }
}
