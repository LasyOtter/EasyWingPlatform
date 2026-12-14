package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.MtrVdReview;

/**
 * MtrVdReview 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface MtrVdReviewService extends IService<MtrVdReview> {

    /** 评审通过并回写供应商等级 */
    void approve(String id, String grade);
}
