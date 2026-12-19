package com.easywing.platform.scm.item.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.item.entity.ItemBarCode;
import com.easywing.platform.scm.item.mapper.ItemBarCodeMapper;
import com.easywing.platform.scm.item.service.ItemBarCodeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ItemBarCode 服务实现
 * <p>
 * 覆盖 CRUD，植入 SKU 编码与条码唯一校验。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemBarCodeServiceImpl extends ServiceImpl<ItemBarCodeMapper, ItemBarCode> implements ItemBarCodeService {

    @Override
    public boolean save(ItemBarCode entity) {
        validateSku(entity);
        validateBarCode(entity);
        return super.save(entity);
    }

    @Override
    public boolean updateById(ItemBarCode entity) {
        validateSku(entity);
        validateBarCode(entity);
        return super.updateById(entity);
    }

    /** SKU 编码唯一（排除自身） */
    private void validateSku(ItemBarCode e) {
        if (!StringUtils.hasText(e.getItemSku())) {
            return;
        }
        LambdaQueryWrapper<ItemBarCode> q = new LambdaQueryWrapper<>();
        q.eq(ItemBarCode::getItemSku, e.getItemSku());
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemBarCode::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "SKU 编码已存在: " + e.getItemSku());
        }
    }

    /** 条码唯一（排除自身） */
    private void validateBarCode(ItemBarCode e) {
        if (!StringUtils.hasText(e.getItemBarCode())) {
            return;
        }
        LambdaQueryWrapper<ItemBarCode> q = new LambdaQueryWrapper<>();
        q.eq(ItemBarCode::getItemBarCode, e.getItemBarCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(ItemBarCode::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "条码已存在: " + e.getItemBarCode());
        }
    }
}
