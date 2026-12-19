package com.easywing.platform.scm.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.production.entity.StorageReturnHeader;

/**
 * 退货入库 服务接口（Task 53）
 * <p>
 * 状态机存 Att4：DRAFT(草稿) -> PENDING(待审核) -> OUTBOUNDED(已出库) -> COMPLETED(已完成)。
 */
public interface StorageReturnHeaderService extends IService<StorageReturnHeader> {

    /** 提交：DRAFT -> PENDING */
    void submit(String id);

    /** 审核通过：PENDING -> OUTBOUNDED（生成出库） */
    void audit(String id);

    /** 出库完成：OUTBOUNDED -> COMPLETED */
    void outbound(String id);
}
