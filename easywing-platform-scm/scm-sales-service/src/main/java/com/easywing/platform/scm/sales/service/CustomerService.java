package com.easywing.platform.scm.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.sales.entity.Customer;

/**
 * 客户管理 服务接口（扩展需求 2）
 * <p>
 * 客户编码自动生成唯一，名称查重；信用额度非负；启停控制订单创建。
 */
public interface CustomerService extends IService<Customer> {

    /** 启用/停用：停用后不可新建销售订单 */
    void setStatus(String id, boolean enabled);
}
