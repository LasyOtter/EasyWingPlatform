package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemPoLimitRoll;
import com.easywing.platform.scm.purchase.mapper.ItemPoLimitRollMapper;
import com.easywing.platform.scm.purchase.service.ItemPoLimitRollService;
import org.springframework.stereotype.Service;

/**
 * 限流滚动周 服务实现
 * <p>
 * 数值非负：weekIndex/poQty。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPoLimitRollServiceImpl
        extends ServiceImpl<ItemPoLimitRollMapper, ItemPoLimitRoll>
        implements ItemPoLimitRollService {

    @Override
    public boolean save(ItemPoLimitRoll entity) {
        if (entity.getWeekIndex() != null && entity.getWeekIndex() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "weekIndex不可为负");
        if (entity.getPoQty() != null && entity.getPoQty() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "poQty不可为负");
        return super.save(entity);
    }
}
