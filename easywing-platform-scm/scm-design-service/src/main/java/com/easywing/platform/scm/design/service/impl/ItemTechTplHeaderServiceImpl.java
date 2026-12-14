package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemTechTplHeader;
import com.easywing.platform.scm.design.entity.ItemTechTplLine;
import com.easywing.platform.scm.design.mapper.ItemStyleTypeDataMapper;
import com.easywing.platform.scm.design.mapper.ItemTechTplHeaderMapper;
import com.easywing.platform.scm.design.mapper.ItemTechTplLineMapper;
import com.easywing.platform.scm.design.service.ItemTechTplHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * 工艺模板 服务实现（原 {@code EXT/ItemTechTpl}）
 * <p>品类必须存在；同品类内模板名称唯一；删除模板级联删除明细。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemTechTplHeaderServiceImpl
        extends ServiceImpl<ItemTechTplHeaderMapper, ItemTechTplHeader>
        implements ItemTechTplHeaderService {

    private final ItemStyleTypeDataMapper styleTypeDataMapper;
    private final ItemTechTplLineMapper lineMapper;

    public ItemTechTplHeaderServiceImpl(ItemStyleTypeDataMapper styleTypeDataMapper,
                                       ItemTechTplLineMapper lineMapper) {
        this.styleTypeDataMapper = styleTypeDataMapper;
        this.lineMapper = lineMapper;
    }

    @Override
    public boolean save(ItemTechTplHeader entity) {
        validate(entity, null);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemTechTplHeader entity) {
        validate(entity, entity.getHeadId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        if (getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        lineMapper.delete(new LambdaQueryWrapper<ItemTechTplLine>()
                .eq(ItemTechTplLine::getHeadId, id.toString()));
        return super.removeById(id);
    }

    @Override
    public List<ItemTechTplLine> lines(String headId) {
        return lineMapper.selectList(new LambdaQueryWrapper<ItemTechTplLine>()
                .eq(ItemTechTplLine::getHeadId, headId)
                .orderByAsc(ItemTechTplLine::getRankNo));
    }

    @Override
    public boolean existsByStyleTypeDataId(String styleTypeDataId) {
        return lambdaQuery().eq(ItemTechTplHeader::getStyleTypeDataId, styleTypeDataId).exists();
    }

    private void validate(ItemTechTplHeader e, String selfId) {
        if (!StringUtils.hasText(e.getStyleTypeDataId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "品类(StyleTypeDataId)必填");
        if (styleTypeDataMapper.selectById(e.getStyleTypeDataId()) == null)
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该品类");
        if (!StringUtils.hasText(e.getTplName()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "模板名称必填");
        boolean dup = lambdaQuery()
                .eq(ItemTechTplHeader::getStyleTypeDataId, e.getStyleTypeDataId())
                .eq(ItemTechTplHeader::getTplName, e.getTplName().trim())
                .ne(selfId != null, ItemTechTplHeader::getHeadId, selfId)
                .exists();
        if (dup)
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("模板名称【%s】已存在，不可以重复添加！", e.getTplName().trim()));
    }
}
