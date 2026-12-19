package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.service.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 库存 服务实现（Task 58/60）
 * <p>
 * MtrCodeId必填、数量非负；冻结量存 Att1（可用=在库−冻结），冻结原因存 Att4。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Override
    public boolean save(Inventory entity) {
        if (!StringUtils.hasText(entity.getMtrCodeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "物料编码(MtrCodeId)必填");
        }
        if (entity.getQuantity() != null && entity.getQuantity() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "库存数量不可为负");
        }
        if (entity.getAtt1() != null && entity.getAtt1() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "冻结数量不可为负");
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Inventory entity) {
        if (entity.getQuantity() != null && entity.getQuantity() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "库存数量不可为负");
        }
        if (entity.getAtt1() != null && entity.getAtt1() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "冻结数量不可为负");
        }
        return super.updateById(entity);
    }

    @Override
    public void freeze(String id, Double qty, String reason) {
        if (qty == null || qty <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "冻结数量必须大于0");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "冻结原因必填");
        }
        Inventory e = getOrThrow(id);
        double availableQty = InventoryService.available(e);
        if (qty > availableQty) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "冻结数量超过可用数量: " + availableQty);
        }
        double frozen = (e.getAtt1() == null ? 0 : e.getAtt1()) + qty;
        lambdaUpdate()
                .eq(Inventory::getId, id)
                .set(Inventory::getAtt1, frozen)
                .set(Inventory::getAtt4, reason)
                .update();
    }

    @Override
    public void unfreeze(String id, String reason) {
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "解冻理由必填");
        }
        Inventory e = getOrThrow(id);
        if (e.getAtt1() == null || e.getAtt1() <= 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "库存无冻结数量");
        }
        lambdaUpdate()
                .eq(Inventory::getId, id)
                .set(Inventory::getAtt1, 0d)
                .set(Inventory::getAtt4, reason)
                .update();
    }

    private Inventory getOrThrow(String id) {
        Inventory e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存不存在: " + id);
        }
        return e;
    }
}
