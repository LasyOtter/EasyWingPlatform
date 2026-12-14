package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.ProductHeader;

/**
 * 采购订单 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ProductHeaderService extends IService<ProductHeader> {

    /** 审核通过 */
    void approve(String headId, String approveUser, String opinion);

    /** 审核驳回 */
    void reject(String headId, String rejectUser, String reason);
}
