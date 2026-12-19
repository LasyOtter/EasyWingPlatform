package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.OutsideItem;
import com.easywing.platform.scm.item.mapper.ItemLookupMapper;
import com.easywing.platform.scm.item.mapper.OutsideItemMapper;
import com.easywing.platform.scm.item.service.OutsideItemService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 外部款号 服务实现（原 {@code DS/OutsideItem}）
 * <p>
 * 原系统该页的「设计款号/颜色唯一」校验在源码中已整体注释（见 OutsideItemController
 * 第 64-147 行全部注释掉），因此这里**不擅自加唯一约束**，只做必要的完整性校验：
 * 有 DsId 时校验设计存在，避免脏引用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OutsideItemServiceImpl extends ServiceImpl<OutsideItemMapper, OutsideItem> implements OutsideItemService {

    private final ItemLookupMapper lookupMapper;

    public OutsideItemServiceImpl(ItemLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    @Override
    public boolean save(OutsideItem entity) {
        validate(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(OutsideItem entity) {
        validate(entity);
        return super.updateById(entity);
    }

    private void validate(OutsideItem e) {
        if (StringUtils.hasText(e.getDsId()) && lookupMapper.countDesignById(e.getDsId()) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, String.format("找不到设计款号【%s】！", e.getDesignCode()));
        }
    }

    /** 列表回填设计/品牌/分类名称（原 _Data 口径） */
    public List<Map<String, Object>> listWithDetail() {
        return lookupMapper.selectOutsideItemWithDetail();
    }
}
