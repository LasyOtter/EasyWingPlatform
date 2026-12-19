package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.DesignMfgSizeHeader;

/**
 * DesignMfgSizeHeader（款号工艺尺寸） 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DesignMfgSizeHeaderService extends IService<DesignMfgSizeHeader> {

    /**
     * 按品类尺寸模板复制尺寸明细（原 `DS/DesignMfg/_Add` 的核心逻辑）。
     * <p>覆盖式：先清空本尺码头的明细再复制，重复调用不会叠加。
     *
     * @param headId    尺码头 HeadId
     * @param tplHeadId 品类尺寸模板 HeadId（DsMfgTplId）
     * @return 复制的尺寸行数
     */
    int copyFromTemplate(String headId, String tplHeadId);
}
