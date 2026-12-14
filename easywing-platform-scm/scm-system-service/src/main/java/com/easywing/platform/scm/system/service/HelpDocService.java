package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.HelpDoc;

/**
 * HelpDoc 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface HelpDocService extends IService<HelpDoc> {

    /** 发布/下架（原 {@code SetStatus}） */
    void publish(String id, boolean publish);

    /** 记录一次查看，浏览量 +1 */
    void recordView(String id);
}
