package com.easywing.platform.scm.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.production.entity.OrderAllot;

/**
 * 供应商订单分配 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface OrderAllotService extends IService<OrderAllot> {

    /** 供应商确认接单（须订单分配已终审） */
    void vdConfirm(String id, String confirmUser);

    /** 供应商取消确认（仅订单处于生产中时可取消） */
    void vdUnconfirm(String id);

    /** 标记已打印 */
    void printFlag(String id, String printUser);
}
