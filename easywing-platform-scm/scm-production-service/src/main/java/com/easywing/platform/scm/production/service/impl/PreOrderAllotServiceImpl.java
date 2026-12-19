package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.PreOrderAllot;
import com.easywing.platform.scm.production.mapper.PreOrderAllotMapper;
import com.easywing.platform.scm.production.service.PreOrderAllotService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * PreOrderAllot 服务实现
 */
@Service
public class PreOrderAllotServiceImpl extends ServiceImpl<PreOrderAllotMapper, PreOrderAllot>
        implements PreOrderAllotService {

    @Override
    public boolean save(PreOrderAllot entity) {
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "OrderNum必填");
        }
        if (!StringUtils.hasText(entity.getVdId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "VdId必填");
        }
        boolean dup = lambdaQuery()
                .eq(PreOrderAllot::getOrderNum, entity.getOrderNum())
                .exists();
        if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "已存在: " + entity.getOrderNum());
        return super.save(entity);
    }
}
