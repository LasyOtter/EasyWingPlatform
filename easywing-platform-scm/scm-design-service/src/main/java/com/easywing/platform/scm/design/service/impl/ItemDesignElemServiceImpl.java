package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemDesignElem;
import com.easywing.platform.scm.design.mapper.ItemDesignElemMapper;
import com.easywing.platform.scm.design.service.ItemDesignElemService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 设计元素 服务实现
 * <p>
 * 必填：elemName。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemDesignElemServiceImpl
        extends ServiceImpl<ItemDesignElemMapper, ItemDesignElem>
        implements ItemDesignElemService {

    @Override
    public boolean save(ItemDesignElem entity) {
        if (!StringUtils.hasText(entity.getElemName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "elemName必填");
        return super.save(entity);
    }
}
