package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.StorageQualityCheckHeader;

/**
 * 采购质检单 服务接口（Task 52）
 */
public interface StorageQualityCheckHeaderService extends IService<StorageQualityCheckHeader> {

    /** 开始质检：PENDING -> CHECKING（状态存 Att4） */
    void startCheck(String id);

    /** 汇总判定提交：全部项目通过=合格，任一不通过=不合格；提交后锁定 */
    void submitResult(String id);
}
