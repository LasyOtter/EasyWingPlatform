package com.easywing.platform.scm.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.inventory.entity.Warehouse;

import java.util.List;

/**
 * 仓库管理 服务接口（Task 54/57）
 * <p>
 * Task 57 库位：库位为 parentId 指向仓库的 Warehouse 行，编码在仓库内唯一。
 */
public interface WarehouseService extends IService<Warehouse> {

    /** 停用仓库 */
    void disable(String id);

    /** 启用仓库 */
    void enable(String id);

    /** 库位列表（Task 57） */
    List<Warehouse> listLocations(String warehouseId);

    /** 新建库位（Task 57）：编码在仓库内唯一 */
    Warehouse createLocation(String warehouseId, Warehouse location);

    /** 更新库位（Task 57） */
    Warehouse updateLocation(String locationId, Warehouse location);

    /** 停用库位（Task 57）：有库存禁止停用 */
    void disableLocation(String locationId);
}
