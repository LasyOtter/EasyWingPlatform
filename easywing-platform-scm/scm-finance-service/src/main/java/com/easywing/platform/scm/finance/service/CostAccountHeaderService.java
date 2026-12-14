package com.easywing.platform.scm.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.finance.entity.CostAccountHeader;

/**
 * 采购结算单 服务接口
 */
public interface CostAccountHeaderService extends IService<CostAccountHeader> {
    /** 提交结算（DRAFT → PENDING） */
    void submit(String id);
    /** 审核通过（PENDING → APPROVED） */
    void approve(String id, String approveUser);
    /** 审核驳回（PENDING → REJECTED） */
    void reject(String id, String reason);
}
