package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemPoLimitStyle;
import com.easywing.platform.scm.purchase.mapper.ItemPoLimitStyleMapper;
import com.easywing.platform.scm.purchase.service.ItemPoLimitStyleService;
import org.springframework.stereotype.Service;

/**
 * 限流款类月度 服务实现
 * <p>
 * 数值非负：mth1/mth2/mth3/mth4/mth5/mth6/mth7/mth8/mth9/mth10/mth11/mth12。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemPoLimitStyleServiceImpl
        extends ServiceImpl<ItemPoLimitStyleMapper, ItemPoLimitStyle>
        implements ItemPoLimitStyleService {

    @Override
    public boolean save(ItemPoLimitStyle entity) {
        if (entity.getMth1() != null && entity.getMth1() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth1不可为负");
        if (entity.getMth2() != null && entity.getMth2() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth2不可为负");
        if (entity.getMth3() != null && entity.getMth3() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth3不可为负");
        if (entity.getMth4() != null && entity.getMth4() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth4不可为负");
        if (entity.getMth5() != null && entity.getMth5() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth5不可为负");
        if (entity.getMth6() != null && entity.getMth6() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth6不可为负");
        if (entity.getMth7() != null && entity.getMth7() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth7不可为负");
        if (entity.getMth8() != null && entity.getMth8() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth8不可为负");
        if (entity.getMth9() != null && entity.getMth9() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth9不可为负");
        if (entity.getMth10() != null && entity.getMth10() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth10不可为负");
        if (entity.getMth11() != null && entity.getMth11() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth11不可为负");
        if (entity.getMth12() != null && entity.getMth12() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "mth12不可为负");
        return super.save(entity);
    }
}
