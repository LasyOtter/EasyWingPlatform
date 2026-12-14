package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.ItemProcTplHeader;
import com.easywing.platform.scm.design.entity.ItemProcTplLine;
import com.easywing.platform.scm.design.entity.ItemStyleTypeData;
import com.easywing.platform.scm.design.mapper.ItemProcTplHeaderMapper;
import com.easywing.platform.scm.design.mapper.ItemProcTplLineMapper;
import com.easywing.platform.scm.design.mapper.ItemStyleTypeDataMapper;
import com.easywing.platform.scm.design.service.ItemProcTplHeaderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * 工序模板 服务实现（原 {@code EXT/ItemProcTpl}）
 * <p>
 * 移植原系统规则：
 * <ol>
 *   <li>品类（StyleTypeDataId）必须存在</li>
 *   <li>同一品类下模板名称（TplName）唯一</li>
 *   <li>删除模板时级联删除其明细</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemProcTplHeaderServiceImpl
        extends ServiceImpl<ItemProcTplHeaderMapper, ItemProcTplHeader>
        implements ItemProcTplHeaderService {

    private final ItemStyleTypeDataMapper styleTypeDataMapper;
    private final ItemProcTplLineMapper lineMapper;

    public ItemProcTplHeaderServiceImpl(ItemStyleTypeDataMapper styleTypeDataMapper,
                                       ItemProcTplLineMapper lineMapper) {
        this.styleTypeDataMapper = styleTypeDataMapper;
        this.lineMapper = lineMapper;
    }

    @Override
    public boolean save(ItemProcTplHeader entity) {
        validate(entity, null);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemProcTplHeader entity) {
        validate(entity, entity.getHeadId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        if (getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        lineMapper.delete(new LambdaQueryWrapper<ItemProcTplLine>()
                .eq(ItemProcTplLine::getHeadId, id.toString()));
        return super.removeById(id);
    }

    /** 明细列表（按排序值升序） */
    public List<ItemProcTplLine> lines(String headId) {
        return lineMapper.selectList(new LambdaQueryWrapper<ItemProcTplLine>()
                .eq(ItemProcTplLine::getHeadId, headId)
                .orderByAsc(ItemProcTplLine::getRankNo));
    }

    private void validate(ItemProcTplHeader e, String selfId) {
        if (!StringUtils.hasText(e.getStyleTypeDataId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "品类(StyleTypeDataId)必填");
        }
        if (styleTypeDataMapper.selectById(e.getStyleTypeDataId()) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到该品类");
        }
        if (!StringUtils.hasText(e.getTplName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "模板名称必填");
        }
        boolean dup = lambdaQuery()
                .eq(ItemProcTplHeader::getStyleTypeDataId, e.getStyleTypeDataId())
                .eq(ItemProcTplHeader::getTplName, e.getTplName().trim())
                .ne(selfId != null, ItemProcTplHeader::getHeadId, selfId)
                .exists();
        if (dup) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    String.format("模板名称【%s】已存在，不可以重复添加！", e.getTplName().trim()));
        }
    }

    /** 供品类删除校验用：该品类下是否已有模板 */
    public boolean existsByStyleTypeDataId(String styleTypeDataId) {
        return lambdaQuery().eq(ItemProcTplHeader::getStyleTypeDataId, styleTypeDataId).exists();
    }

    /** 供品类引用查询（保留原语义） */
    public ItemStyleTypeData styleTypeData(String id) {
        return styleTypeDataMapper.selectById(id);
    }
}
