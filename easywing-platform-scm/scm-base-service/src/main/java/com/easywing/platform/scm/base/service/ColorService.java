package com.easywing.platform.scm.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.base.entity.Color;

/**
 * 颜色字典 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ColorService extends IService<Color> {

    /**
     * 更新颜色分类（原 {@code PO/ColorCategory/Index_Edit}）。
     * <p>只更新采购分类与备注；首次填写时记录创建人/时间，之后记录修改人/时间。
     */
    void updatePoCategory(String id, String poColorCategory, String poRemark);
}
