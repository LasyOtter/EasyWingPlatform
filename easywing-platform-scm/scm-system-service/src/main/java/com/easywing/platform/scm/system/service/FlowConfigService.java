package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.FlowConfig;

import java.util.Map;

/**
 * FlowConfig 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface FlowConfigService extends IService<FlowConfig> {

    /**
     * 发布流程定义（校验完整性 + 版本号递增）
     * <p>草稿或已停用流程均可发布；已停用重新发布视为一次升版（V1 -> V2 ...）。
     */
    void publish(Integer id);

    /** 停用流程定义 */
    void disable(Integer id);

    /**
     * 审批动作（写审批历史，curLevel 推进）
     *
     * @param pass true=通过 false=驳回（驳回时 opinion 必填）
     */
    void approve(Integer id, boolean pass, String opinion, String user);

    /**
     * 启动审批实例：按 flowCode(=FlowConfig.Name) 查 PUBLISHED 流程定义，
     * 写起点 AuditHis（BsnId=业务单据id，CurActionId=0，PENDING）。
     * 复用 AuditHis 作审批实例状态源（零新表）。
     *
     * @param flowCode 流程编码（=FlowConfig.Name，如 BOM_VERSION）；同时写入 AuditHis.PageName
     * @param bsnId    业务单据 id
     * @param bsnType  单据类型（存入 AuditHis.Att1 保留业务语义）
     * @param user     操作人
     * @return 流程定义（含 Level）
     */
    FlowConfig startApproval(String flowCode, String bsnId, String bsnType, String user);

    /**
     * 按业务单据推进审批：按 bsnId 的审批链推导状态（CurActionId 取最大层级），
     * 按 PageName(=flowCode) 反查 FlowConfig.Level 判断末级。
     *
     * @param bsnId   业务单据 id
     * @param pass    true=通过 false=驳回（驳回 opinion 必填）
     * @param opinion 审批意见
     * @param user    操作人
     * @return {finished:是否到末级/驳回终态, passed:是否通过, level:总级数, curLevel:当前级}
     */
    Map<String, Object> approveBsn(String bsnId, boolean pass, String opinion, String user);
}
