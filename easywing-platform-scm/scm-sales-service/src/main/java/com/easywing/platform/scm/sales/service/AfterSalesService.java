package com.easywing.platform.scm.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.sales.entity.AfterSales;

/**
 * 售后工单 服务接口（扩展需求 4）
 * <p>
 * 状态存 Status 字段：PENDING(待受理) -> PROCESSING(处理中) -> CLOSED(已关闭，仅可查看)。
 */
public interface AfterSalesService extends IService<AfterSales> {

    /** 受理：PENDING -> PROCESSING */
    void accept(String id);

    /** 关闭：PROCESSING -> CLOSED（责任方与处理结论必填） */
    void close(String id, String responsibleParty, String conclusion);
}
