package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.TechAttr;

import java.util.List;
import java.util.Map;

/**
 * TechAttr 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface TechAttrService extends IService<TechAttr> {

    /** 某设计档案的工艺属性列表（Task 32） */
    List<TechAttr> listByDsId(String dsId);

    /**
     * 启用/停用工艺属性。
     * <p>启用直接生效；停用需主管审批（SYS_FlowConfig 流程 {@code TECH_ATTR_DISABLE}），
     * 审批通过才真正停用。
     *
     * @param id      工艺属性 id
     * @param enabled true=启用；false=提交停用审批
     * @param opinion 停用说明（停用时必填）
     * @param user    操作人
     * @return {id, enabled, approvalRequired, finished, message}
     */
    Map<String, Object> setEnabled(String id, boolean enabled, String opinion, String user);
}
