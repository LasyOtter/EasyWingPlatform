package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielHeader;

/**
 * ApplyMaterielHeader 服务接口
 * <p>
 * 采购申请（Task 44）审批流（Task 45）与询价单（Task 47）共用本表，
 * 状态存 Att4，询价单以 OrderCatagory=INQUIRY 区分。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ApplyMaterielHeaderService extends IService<ApplyMaterielHeader> {

    /** 提交申请：DRAFT -> PENDING（至少一条明细且数量>0） */
    void submit(String id);

    /** 审批通过：PENDING -> APPROVED（经 SYS_FlowConfig 多级审批，末级通过才终态） */
    void approve(String id);

    /** 审批驳回：PENDING -> REJECTED（驳回意见必填） */
    void reject(String id, String opinion);

    /** 撤回：PENDING -> DRAFT */
    void withdraw(String id);

    /** 发出询价：DRAFT -> INQUIRING（仅 OrderCatagory=INQUIRY） */
    void inquiryIssue(String id);

    /** 登记报价完成：INQUIRING -> QUOTED */
    void inquiryQuote(String id);

    /** 询价关闭：QUOTED -> CLOSED（比价完成或终止询价） */
    void inquiryClose(String id);
}
