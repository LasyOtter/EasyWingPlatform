package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemTechTplLine;
import com.easywing.platform.scm.design.mapper.ItemTechTplLineMapper;
import com.easywing.platform.scm.design.service.ItemTechTplLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工艺模板明细 服务实现：同一模板内工艺数据不可重复。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemTechTplLineServiceImpl
        extends ServiceImpl<ItemTechTplLineMapper, ItemTechTplLine>
        implements ItemTechTplLineService {

    @Override
    public boolean save(ItemTechTplLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "模板头(HeadId)必填");
        if (!StringUtils.hasText(entity.getTechDataId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "工艺数据必填");
        boolean dup = lambdaQuery()
                .eq(ItemTechTplLine::getHeadId, entity.getHeadId())
                .eq(ItemTechTplLine::getTechDataId, entity.getTechDataId())
                .exists();
        if (dup)
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该工艺数据已存在，不可重复添加！");
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemTechTplLine entity) {
        if (StringUtils.hasText(entity.getTechDataId())) {
            boolean dup = lambdaQuery()
                    .eq(ItemTechTplLine::getHeadId, entity.getHeadId())
                    .eq(ItemTechTplLine::getTechDataId, entity.getTechDataId())
                    .ne(ItemTechTplLine::getLineId, entity.getLineId())
                    .exists();
            if (dup)
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该工艺数据已存在，不可重复添加！");
        }
        return super.updateById(entity);
    }
}
