package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemTechData;
import com.easywing.platform.scm.design.mapper.ItemTechDataMapper;
import com.easywing.platform.scm.design.service.ItemTechDataService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工艺数据 服务实现
 * <p>
 * 必填：procName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemTechDataServiceImpl
        extends ServiceImpl<ItemTechDataMapper, ItemTechData>
        implements ItemTechDataService {

    @Override
    public boolean save(ItemTechData entity) {
        if (!StringUtils.hasText(entity.getProcName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "procName必填");
        return super.save(entity);
    }
}
