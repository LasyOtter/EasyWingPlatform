package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.Config;

/**
 * Config 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ConfigService extends IService<Config> {

    /** 启用/停用配置项 */
    void setEnabled(Integer id, boolean enabled);
}
