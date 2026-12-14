package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ItemMaterielLine;
import com.easywing.platform.scm.purchase.mapper.ItemMaterielLineMapper;
import com.easywing.platform.scm.purchase.service.ItemMaterielLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 物料需求行 服务实现
 * <p>
 * 必填：headId/itemSkcId。
 * 数值非负：quantity。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ItemMaterielLineServiceImpl
        extends ServiceImpl<ItemMaterielLineMapper, ItemMaterielLine>
        implements ItemMaterielLineService {

    @Override
    public boolean save(ItemMaterielLine entity) {
        if (!StringUtils.hasText(entity.getHeadId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "headId必填");
        if (!StringUtils.hasText(entity.getItemSkcId()))
            throw new BizException(ErrorCode.MISSING_PARAMETER, "itemSkcId必填");
        if (entity.getQuantity() != null && entity.getQuantity() < 0)
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "quantity不可为负");
        return super.save(entity);
    }
}
