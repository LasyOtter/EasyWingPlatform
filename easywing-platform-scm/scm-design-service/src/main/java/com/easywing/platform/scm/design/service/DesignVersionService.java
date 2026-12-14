package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.DesignVersion;

import java.util.List;

/**
 * 设计版本 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DesignVersionService extends IService<DesignVersion> {

    /** 某设计档案的版本时间线（新→旧） */
    List<DesignVersion> listByDsId(String dsId);

    /** 当前生效版本 */
    DesignVersion getCurrent(String dsId);
}
