package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemPoVd;
import com.easywing.platform.scm.purchase.mapper.ItemPoVdMapper;
import com.easywing.platform.scm.purchase.service.ItemPoVdService;
import org.springframework.stereotype.Service;

/**
 * 供应商产能 服务实现
 * <p>
 * 数值非负：planQty/mthCapacityQty。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPoVdServiceImpl
        extends ServiceImpl<ItemPoVdMapper, ItemPoVd>
        implements ItemPoVdService {

    @Override
    public boolean save(ItemPoVd entity) {
        if (entity.getPlanQty() != null && entity.getPlanQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "planQty不可为负");
        if (entity.getMthCapacityQty() != null && entity.getMthCapacityQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mthCapacityQty不可为负");
        return super.save(entity);
    }
}
