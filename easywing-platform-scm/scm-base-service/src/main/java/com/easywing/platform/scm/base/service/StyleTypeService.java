package com.easywing.platform.scm.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.base.entity.StyleType;

import java.util.List;

/**
 * 款式类型 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface StyleTypeService extends IService<StyleType> {

    /** 分类树（按 RankNo 升序，前端按 ParentId 组装层级） */
    List<StyleType> tree();

    /** 启用/停用（停用时校验存在关联设计档案则禁止，Task 22） */
    void setStatus(String id, boolean enabled);
}
