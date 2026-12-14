package com.easywing.platform.scm.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.production.entity.DelayApplyHeader;

/**
 * DelayApplyHeader 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DelayApplyHeaderService extends IService<DelayApplyHeader> {

    /**
     * 货期提前申请的前置校验（原 {@code PDC/EarlyDelivery/Check_Add}）。
     * <p>只有当该采购行已有延期申请记录时，才允许申请提前交付。
     *
     * @param poProductLineId 采购行ID
     * @return true=可申请提前
     */
    boolean canApplyEarly(String poProductLineId);
}
