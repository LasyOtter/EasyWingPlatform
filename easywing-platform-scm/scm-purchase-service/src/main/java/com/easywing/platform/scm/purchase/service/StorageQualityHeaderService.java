package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.StorageQualityHeader;

/**
 * 入库质检单 服务接口（Task 52）
 */
public interface StorageQualityHeaderService extends IService<StorageQualityHeader> {

    /** 完成入库质检：PENDING -> STORED（状态存 Att4） */
    void complete(String id);
}
