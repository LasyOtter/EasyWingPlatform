package com.easywing.platform.scm.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.production.entity.MerchandiserInfo;

/**
 * MerchandiserInfo 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MerchandiserInfoService extends IService<MerchandiserInfo> {

    /**
     * 修改跟单员（原 {@code PDC/Merchandiser/setMerchandiser}）。
     * <p>按采购行反查采购单号，再定位生产订单分配记录并更新跟单员。
     *
     * @return 更新后的跟单员
     */
    String setMerchandiser(String poProductLineId, String merchandiser);
}
