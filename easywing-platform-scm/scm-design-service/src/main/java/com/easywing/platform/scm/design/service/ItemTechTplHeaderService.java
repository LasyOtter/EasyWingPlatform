package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.ItemTechTplHeader;
import com.easywing.platform.scm.design.entity.ItemTechTplLine;

import java.util.List;

/**
 * ItemTechTplHeader 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ItemTechTplHeaderService extends IService<ItemTechTplHeader> {

    /** 明细列表（按排序值升序） */
    List<ItemTechTplLine> lines(String headId);

    /** 该品类下是否已有模板 */
    boolean existsByStyleTypeDataId(String styleTypeDataId);
}
