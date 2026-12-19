package com.easywing.platform.scm.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.inventory.entity.Inventory;

/**
 * 库存 服务接口（Task 58/60）
 * <p>
 * 冻结量存 Att1（可用数量 = Quantity − Att1），冻结原因存 Att4。
 */
public interface InventoryService extends IService<Inventory> {

    /** 冻结库存：冻结量 >0 且 ≤ 可用数量，原因必填 */
    void freeze(String id, Double qty, String reason);

    /** 解冻：冻结量归零，理由必填 */
    void unfreeze(String id, String reason);

    /** 可用数量 = 在库 − 冻结 */
    static double available(Inventory e) {
        double freeze = e.getAtt1() == null ? 0 : e.getAtt1();
        return (e.getQuantity() == null ? 0 : e.getQuantity()) - freeze;
    }
}
