package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.DevBomVersion;

import java.util.List;

/**
 * BOM版本 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DevBomVersionService extends IService<DevBomVersion> {

    /** 某 BOM 的版本列表（新→旧） */
    List<DevBomVersion> listByHeadId(String headId);

    /** 当前生效版本 */
    DevBomVersion getCurrent(String headId);
}
