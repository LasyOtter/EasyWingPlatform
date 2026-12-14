package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.Notice;

/**
 * Notice 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface NoticeService extends IService<Notice> {

    /** 发布通知 */
    void publish(Integer id, String user);

    /** 撤回通知 */
    void recall(Integer id);

    /** 标记已读（写阅读日志 + 浏览量+1） */
    void read(Integer id, String user);

    /** 批量已读 */
    void batchRead(java.util.List<Integer> ids, String user);
}
