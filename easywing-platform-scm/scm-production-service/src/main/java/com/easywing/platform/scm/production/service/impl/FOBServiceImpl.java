package com.easywing.platform.scm.production.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.FOB;
import com.easywing.platform.scm.production.mapper.FOBMapper;
import com.easywing.platform.scm.production.service.FOBService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * FOB 服务实现
 */
@Service
public class FOBServiceImpl
        extends ServiceImpl<FOBMapper, FOB>
        implements FOBService {

    @Override
    public boolean save(FOB entity) {
        if (!StringUtils.hasText(entity.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "OrderNum必填");
        }
        boolean dup = lambdaQuery().eq(FOB::getOrderNum, entity.getOrderNum()).exists();
        if (dup) throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "已存在: " + entity.getOrderNum());
        return super.save(entity);
    }
}
