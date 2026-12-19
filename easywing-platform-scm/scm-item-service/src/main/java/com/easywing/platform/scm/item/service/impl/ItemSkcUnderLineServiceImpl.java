package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemSkcUnderLine;
import com.easywing.platform.scm.item.mapper.ItemSkcUnderLineMapper;
import com.easywing.platform.scm.item.service.ItemSkcUnderLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ItemSkcUnderLine 服务实现
 * <p>
 * 覆盖 CRUD，植入「同一款号下颜色 SKU 组合去重」校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemSkcUnderLineServiceImpl extends ServiceImpl<ItemSkcUnderLineMapper, ItemSkcUnderLine>
        implements ItemSkcUnderLineService {

    @Override
    public boolean save(ItemSkcUnderLine entity) {
        validateUnique(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemSkcUnderLine entity) {
        validateUnique(entity);
        return super.updateById(entity);
    }

    /** 同一款号下颜色唯一（SKU 组合去重） */
    private void validateUnique(ItemSkcUnderLine e) {
        if (!StringUtils.hasText(e.getItemSkc())) {
            return;
        }
        LambdaQueryWrapper<ItemSkcUnderLine> q = new LambdaQueryWrapper<>();
        q.eq(ItemSkcUnderLine::getItemSkc, e.getItemSkc());
        if (StringUtils.hasText(e.getColorId())) {
            q.eq(ItemSkcUnderLine::getColorId, e.getColorId());
        }
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemSkcUnderLine::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该款号下颜色 SKU 已存在: " + e.getItemSkc());
        }
    }
}
