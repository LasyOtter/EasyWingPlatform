package com.easywing.platform.scm.item.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.item.entity.ItemProp;

/**
 * ItemProp 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ItemPropService extends IService<ItemProp> {

    /** 启用/停用属性项（停用校验仍被分类关联引用则禁止，Task 40） */
    void setEnabled(String id, boolean enabled);
}
