package com.easywing.platform.scm.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.inventory.entity.InvWarning;

/**
 * 库存预警 服务接口（Task 62）
 * <p>
 * 状态存 Status 字段：PENDING(待处理) -> CONFIRMED(已确认) -> HANDLED(已处理)。
 */
public interface InvWarningService extends IService<InvWarning> {

    /** 扫描安全库存配置生成缺货预警（库存<安全库存按偏离程度分级） */
    int generate();

    /** 确认预警：PENDING -> CONFIRMED */
    void confirm(String id);

    /** 处理预警：-> HANDLED（处理方式与说明必填） */
    void handle(String id, String method, String desc);
}
