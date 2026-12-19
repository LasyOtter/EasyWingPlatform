package com.easywing.platform.scm.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.finance.entity.PrePayHeader;

/**
 * 预付款 服务接口
 */
public interface PrePayHeaderService extends IService<PrePayHeader> {
    /** 提交审核（DRAFT → PENDING） */
    void submit(String id);
    /** 审核通过（PENDING → APPROVED） */
    void approve(String id);
}
