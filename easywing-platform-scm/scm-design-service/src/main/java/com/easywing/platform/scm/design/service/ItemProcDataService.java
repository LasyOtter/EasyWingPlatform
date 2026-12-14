package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.ItemProcData;

import java.util.List;

/**
 * ItemProcData 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ItemProcDataService extends IService<ItemProcData> {

    /** 工序列表（平铺按时间正序，前端按 Att5 父工序组装多级树，Task 32） */
    List<ItemProcData> tree();
}
