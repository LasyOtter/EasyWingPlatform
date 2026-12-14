package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemTechTpl;
import com.easywing.platform.scm.design.mapper.ItemTechTplMapper;
import com.easywing.platform.scm.design.service.ItemTechTplService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 款式工艺模板行 服务实现
 * <p>
 * 必填：headId。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemTechTplServiceImpl
        extends ServiceImpl<ItemTechTplMapper, ItemTechTpl>
        implements ItemTechTplService {

    @Override
    public boolean save(ItemTechTpl entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId必填");
        return super.save(entity);
    }
}
