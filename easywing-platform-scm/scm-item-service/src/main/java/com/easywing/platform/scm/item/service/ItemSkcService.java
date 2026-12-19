package com.easywing.platform.scm.item.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.item.entity.ItemSkc;

/**
 * 商品 SKC 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ItemSkcService extends IService<ItemSkc> {

    /** 提交审核：DRAFT/REJECTED -> PENDING */
    void submitAudit(String id);

    /** 审核通过：PENDING -> APPROVED（校验主档完整性） */
    void approve(String id, String comment);

    /** 审核驳回：PENDING -> REJECTED（原因必填） */
    void reject(String id, String reason);

    /** 上/下架（校验已审核 + 价格完整） */
    void changeStatus(String id, boolean enabled);
}
