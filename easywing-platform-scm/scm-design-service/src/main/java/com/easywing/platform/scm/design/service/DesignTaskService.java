package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.DesignTask;

import java.util.List;

/**
 * 设计协同任务 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DesignTaskService extends IService<DesignTask> {

    /** 某设计档案的协同任务列表 */
    List<DesignTask> listByDsId(String dsId);

    /** 任务状态流转（PENDING → PROCESSING → COMPLETED） */
    void updateStatus(String id, String status);
}
