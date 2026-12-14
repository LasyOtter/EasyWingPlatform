package com.easywing.platform.scm.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.sales.entity.Logistics;

/**
 * 物流单 服务接口（扩展需求 3）
 * <p>
 * 状态存 Status 字段：PENDING(待发货) -> IN_TRANSIT(运输中) -> SIGNED(已签收)，
 * 任一状态可标记 ABMAL(异常)。
 */
public interface LogisticsService extends IService<Logistics> {

    /** 交承运商：PENDING -> IN_TRANSIT */
    void ship(String id);

    /** 标记异常：-> ABNORMAL */
    void abnormal(String id);
}
