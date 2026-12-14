package com.easywing.platform.scm.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.Warehouse;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.mapper.WarehouseMapper;
import com.easywing.platform.scm.inventory.service.WarehouseService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.List;

/**
 * 仓库管理 服务实现（Task 54/57）
 * <p>
 * 仓库编码唯一、名称必填、启用/停用状态机；
 * Task 57 库位：库位为 parentId 指向仓库的 Warehouse 行，
 * 编码在仓库内唯一，有库存库位禁止停用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {

    private final InventoryMapper inventoryMapper;

    public WarehouseServiceImpl(InventoryMapper inventoryMapper) {
        this.inventoryMapper = inventoryMapper;
    }

    /** 仓库编码唯一（排除自身） */
    private void validateCode(Warehouse e) {
        if (!StringUtils.hasText(e.getWarehouseCode())) {
            return;
        }
        LambdaQueryWrapper<Warehouse> q = new LambdaQueryWrapper<>();
        q.eq(Warehouse::getWarehouseCode, e.getWarehouseCode());
        if (StringUtils.hasText(e.getId())) {
            q.ne(Warehouse::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "仓库编码已存在: " + e.getWarehouseCode());
        }
    }

    @Override
    public boolean save(Warehouse entity) {
        if (!StringUtils.hasText(entity.getWarehouseName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "仓库名称(WarehouseName)必填");
        }
        validateCode(entity);
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(Boolean.TRUE);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Warehouse entity) {
        if (getById(entity.getId()) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "仓库不存在: " + entity.getId());
        }
        validateCode(entity);
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        if (getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "仓库不存在: " + id);
        }
        Long stockCount = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getWarehouseLocationId, id.toString()));
        if (stockCount != null && stockCount > 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "存在库存，禁止删除仓库");
        }
        return super.removeById(id);
    }

    @Override
    public void disable(String id) {
        Warehouse e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "仓库不存在: " + id);
        }
        Long stockCount = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getWarehouseLocationId, id));
        if (stockCount != null && stockCount > 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "存在库存，禁止停用");
        }
        e.setIsEnabled(Boolean.FALSE);
        super.updateById(e);
    }

    @Override
    public void enable(String id) {
        Warehouse e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "仓库不存在: " + id);
        }
        e.setIsEnabled(Boolean.TRUE);
        super.updateById(e);
    }

    // ==================== Task 57 库位管理 ====================

    @Override
    public List<Warehouse> listLocations(String warehouseId) {
        if (!StringUtils.hasText(warehouseId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "仓库(warehouseId)必填");
        }
        return lambdaQuery().eq(Warehouse::getParentId, warehouseId).list();
    }

    @Override
    public Warehouse createLocation(String warehouseId, Warehouse location) {
        if (getById(warehouseId) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "仓库不存在: " + warehouseId);
        }
        if (!StringUtils.hasText(location.getWarehouseCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "库位编码(WarehouseCode)必填");
        }
        if (!StringUtils.hasText(location.getWarehouseName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "库位名称(WarehouseName)必填");
        }
        boolean dup = lambdaQuery().eq(Warehouse::getParentId, warehouseId)
                .eq(Warehouse::getWarehouseCode, location.getWarehouseCode()).exists();
        if (dup) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "库位编码在仓库内已存在: " + location.getWarehouseCode());
        }
        location.setParentId(warehouseId);
        if (location.getIsEnabled() == null) {
            location.setIsEnabled(Boolean.TRUE);
        }
        save(location);
        return location;
    }

    @Override
    public Warehouse updateLocation(String locationId, Warehouse location) {
        Warehouse old = getById(locationId);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库位不存在: " + locationId);
        }
        if (StringUtils.hasText(location.getWarehouseCode())
                && !location.getWarehouseCode().equals(old.getWarehouseCode())) {
            boolean dup = lambdaQuery().eq(Warehouse::getParentId, old.getParentId())
                    .eq(Warehouse::getWarehouseCode, location.getWarehouseCode())
                    .ne(Warehouse::getId, locationId).exists();
            if (dup) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        "库位编码在仓库内已存在: " + location.getWarehouseCode());
            }
        }
        location.setId(locationId);
        location.setParentId(old.getParentId());
        updateById(location);
        return location;
    }

    @Override
    public void disableLocation(String locationId) {
        Warehouse old = getById(locationId);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库位不存在: " + locationId);
        }
        Long stockCount = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getWarehouseLocationId, locationId));
        if (stockCount != null && stockCount > 0) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "库位存在库存，禁止停用");
        }
        old.setIsEnabled(Boolean.FALSE);
        super.updateById(old);
    }
}
