package com.easywing.platform.scm.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.sales.entity.SoHeader;

/**
 * 销售订单 服务接口（Task 71）
 * <p>
 * 状态机存 OrderStatus 字段：
 * DRAFT(草稿) -> PENDING(待审核) -> APPROVED(已审核) -> ALLOCATED(配货)
 * -> SHIPPED(发货) -> SIGNED(签收) -> COMPLETED(完成)；
 * DRAFT/PENDING/APPROVED 可取消 -> CANCELLED。
 */
public interface SoHeaderService extends IService<SoHeader> {

    /** 提交：DRAFT -> PENDING */
    void submit(String id);

    /** 审核通过：PENDING -> APPROVED */
    void approve(String id);

    /** 审核驳回：PENDING -> DRAFT（意见必填，存 Att5） */
    void reject(String id, String opinion);

    /** 开始配货：APPROVED -> ALLOCATED */
    void allocate(String id);

    /** 发货：ALLOCATED -> SHIPPED */
    void ship(String id);

    /** 签收：SHIPPED -> SIGNED */
    void sign(String id);

    /** 结算完成：SIGNED -> COMPLETED */
    void complete(String id);

    /** 取消：DRAFT/PENDING/APPROVED -> CANCELLED */
    void cancel(String id);
}
