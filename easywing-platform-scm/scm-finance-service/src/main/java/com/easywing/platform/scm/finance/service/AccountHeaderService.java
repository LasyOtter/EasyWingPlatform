package com.easywing.platform.scm.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.finance.entity.AccountHeader;

/**
 * 应付账款 服务接口
 */
public interface AccountHeaderService extends IService<AccountHeader> {
    /** 核销（CheckNo + CheckAmt 已填写后标记已核） */
    void verify(String id, String checkNo);
    /** 关闭应付 */
    void close(String id);
    /** 合同签订（Task 49：供应商编码有效且核对金额>0，状态存 Att4） */
    void sign(String id);
    /** 合同终止（原因必填，终止后不可再关联新订单） */
    void terminate(String id, String reason);
}
