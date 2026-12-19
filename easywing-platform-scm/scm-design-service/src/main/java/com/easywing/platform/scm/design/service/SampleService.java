package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.Sample;

/**
 * 样品管理 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface SampleService extends IService<Sample> {

    /** 开始制作：待制作 -> 制作中 */
    void startProduce(String id);

    /** 提交评审：制作中 -> 待评审 */
    void submitReview(String id);

    /** 完成：待评审 -> 已完成 */
    void complete(String id);

    /** 样衣外发/库存列表（原 SamplePutOut._Data / SampleInvIn._Data）：工单+设计+颜色+仓库名回填 */
    com.easywing.platform.scm.common.api.PageResult<java.util.Map<String, Object>> pageWithDetail(
            com.easywing.platform.scm.common.api.PageQuery query, String designCode, String sampleNo);

    /** 样衣入库/库存按样衣编号唯一校验后新增（原 SampleInvIn._Add） */
    Sample createSample(Sample entity);
}
