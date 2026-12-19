package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.MaterielHeader;

/**
 * 物料采购订单 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MaterielHeaderService extends IService<MaterielHeader> {

    /** 确认订单：草稿 -> 已确认 */
    void confirm(String id);

    /** 关闭订单 */
    void close(String id);
}
