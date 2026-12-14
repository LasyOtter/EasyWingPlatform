package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemPoLimit;
import com.easywing.platform.scm.purchase.mapper.ItemPoLimitMapper;
import com.easywing.platform.scm.purchase.service.ItemPoLimitService;
import org.springframework.stereotype.Service;

/**
 * 采购限流 服务实现
 * <p>
 * 数值非负：planLimit。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPoLimitServiceImpl
        extends ServiceImpl<ItemPoLimitMapper, ItemPoLimit>
        implements ItemPoLimitService {

    @Override
    public boolean save(ItemPoLimit entity) {
        if (entity.getPlanLimit() != null && entity.getPlanLimit() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planLimit不可为负");
        return super.save(entity);
    }
}
