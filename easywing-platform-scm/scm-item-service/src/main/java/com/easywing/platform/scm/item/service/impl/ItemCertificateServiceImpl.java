package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemCertificate;
import com.easywing.platform.scm.item.mapper.ItemCertificateMapper;
import com.easywing.platform.scm.item.mapper.ItemLookupMapper;
import com.easywing.platform.scm.item.service.ItemCertificateService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 合格证 服务实现（原 {@code DS/ItemCertificate}）
 * <p>移植原系统三条校验：
 * <ol>
 *   <li>SKC 必须存在于大货款号（DS_ItemSkc）</li>
 *   <li>尺码代码必须存在于尺码表（BASE_Size）</li>
 *   <li>SKU 全局唯一</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemCertificateServiceImpl extends ServiceImpl<ItemCertificateMapper, ItemCertificate>
        implements ItemCertificateService {

    private final ItemLookupMapper lookupMapper;

    public ItemCertificateServiceImpl(ItemLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    @Override
    public boolean save(ItemCertificate entity) {
        validate(entity, null);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemCertificate entity) {
        validate(entity, entity.getId());
        return super.updateById(entity);
    }

    private void validate(ItemCertificate e, String selfId) {
        if (StringUtils.hasText(e.getItemSkc()) && lookupMapper.countSkcByItemSkc(e.getItemSkc()) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, String.format("SKC【%s】不存在大货款号管理中！", e.getItemSkc()));
        }
        if (StringUtils.hasText(e.getSizeCode()) && lookupMapper.countSizeByCode(e.getSizeCode()) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, String.format("尺码代码【%s】不存在尺码中！", e.getSizeCode()));
        }
        if (StringUtils.hasText(e.getItemSku())) {
            LambdaQueryWrapper<ItemCertificate> q = new LambdaQueryWrapper<>();
            q.eq(ItemCertificate::getItemSku, e.getItemSku());
            if (StringUtils.hasText(selfId)) {
                q.ne(ItemCertificate::getId, selfId);
            }
            if (count(q) > 0) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS, String.format("SKU【%s】已存在，不可以重复添加！", e.getItemSku()));
            }
        }
    }

    /** 列表回填款号/设计/尺码名称（原 _Data 的关联口径） */
    public List<Map<String, Object>> listWithDetail() {
        return lookupMapper.selectCertificateWithDetail();
    }
}
