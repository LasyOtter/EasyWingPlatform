package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProduceProc;
import com.easywing.platform.scm.design.mapper.ItemProduceProcMapper;
import com.easywing.platform.scm.design.service.ItemProduceProcService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 生产工序 服务实现
 * <p>
 * 必填：procName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProduceProcServiceImpl
        extends ServiceImpl<ItemProduceProcMapper, ItemProduceProc>
        implements ItemProduceProcService {

    @Override
    public boolean save(ItemProduceProc entity) {
        if (!StringUtils.hasText(entity.getProcName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "procName必填");
        return super.save(entity);
    }
}
