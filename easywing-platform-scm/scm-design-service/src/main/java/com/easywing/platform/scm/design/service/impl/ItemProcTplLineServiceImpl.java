package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProcTplLine;
import com.easywing.platform.scm.design.mapper.ItemProcTplLineMapper;
import com.easywing.platform.scm.design.service.ItemProcTplLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工序模板明细 服务实现（原 {@code ItemProcTplLine_Add/_Edit}）
 * <p>同一模板内工序档案（ProcDataId）不可重复；工序档案必须存在。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProcTplLineServiceImpl
        extends ServiceImpl<ItemProcTplLineMapper, ItemProcTplLine>
        implements ItemProcTplLineService {

    private final com.easywing.platform.scm.design.mapper.ItemProcDataMapper procDataMapper;

    public ItemProcTplLineServiceImpl(com.easywing.platform.scm.design.mapper.ItemProcDataMapper procDataMapper) {
        this.procDataMapper = procDataMapper;
    }

    @Override
    public boolean save(ItemProcTplLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "模板头(HeadId)必填");
        if (!StringUtils.hasText(entity.getProcDataId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "工序档案必填");
        if (procDataMapper.selectById(entity.getProcDataId()) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工序档案ID不存在，请重新选择！");
        boolean dup = lambdaQuery()
                .eq(ItemProcTplLine::getHeadId, entity.getHeadId())
                .eq(ItemProcTplLine::getProcDataId, entity.getProcDataId())
                .exists();
        if (dup)
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该工序档案ID已存在，不可重复添加！");
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemProcTplLine entity) {
        if (StringUtils.hasText(entity.getProcDataId())) {
            boolean dup = lambdaQuery()
                    .eq(ItemProcTplLine::getHeadId, entity.getHeadId())
                    .eq(ItemProcTplLine::getProcDataId, entity.getProcDataId())
                    .ne(ItemProcTplLine::getLineId, entity.getLineId())
                    .exists();
            if (dup)
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "该工序档案ID已存在，不可重复添加！");
        }
        return super.updateById(entity);
    }

    /** 供工序档案删除保护使用 */
    public long countByProcDataId(String procDataId) {
        return count(new LambdaQueryWrapper<ItemProcTplLine>().eq(ItemProcTplLine::getProcDataId, procDataId));
    }
}
