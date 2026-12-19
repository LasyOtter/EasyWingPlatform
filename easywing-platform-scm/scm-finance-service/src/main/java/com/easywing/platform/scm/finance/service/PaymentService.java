package com.easywing.platform.scm.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.finance.entity.Payment;

/**
 * 付款管理 服务接口
 */
public interface PaymentService extends IService<Payment> {
    /** 登记付款（PaymentNo 唯一，PayAmt > 0） */
    void register(Payment payment);
}
