package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemTailorProc;
import com.easywing.platform.scm.design.mapper.ItemTailorProcMapper;
import com.easywing.platform.scm.design.service.ItemTailorProcService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 裁剪工序 服务实现
 * <p>
 * 必填：procName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemTailorProcServiceImpl
        extends ServiceImpl<ItemTailorProcMapper, ItemTailorProc>
        implements ItemTailorProcService {

    @Override
    public boolean save(ItemTailorProc entity) {
        if (!StringUtils.hasText(entity.getProcName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "procName必填");
        return super.save(entity);
    }
}
