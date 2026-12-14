package com.easywing.platform.scm.design.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import com.easywing.platform.scm.design.entity.DevBomVersion;

import java.util.List;

/**
 * BOM管理 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface DevBomHeaderService extends IService<DevBomHeader> {

    /** 提交：DRAFT -> PENDING */
    void submit(String id);

    /** 生效：PENDING -> APPROVED */
    void effect(String id);

    /** 作废 */
    void voidBom(String id);

    /** 创建新版本（仅已生效 BOM，变更原因必填，继承当前行快照） */
    DevBomVersion newVersion(String id, String reason);

    /** 版本列表（新→旧） */
    List<DevBomVersion> listVersions(String id);

    /** 提交版本审批：DRAFT/REJECTED -> PENDING */
    void submitVersion(String versionId);

    /** 版本生效：PENDING -> APPROVED，旧生效版本转历史（经 SYS_FlowConfig 审批，末级通过才生效） */
    void effectVersion(String versionId);

    /** 版本驳回：PENDING -> REJECTED */
    void rejectVersion(String versionId);

    /** BOM复制（目标设计必选，用量按比例缩放） */
    DevBomHeader copy(String id, String targetDsId, Double scale);

    /** 发起变更：APPROVED/REJECTED -> CHANGE_PENDING（变更原因必填） */
    void applyChange(String id, String reason);

    /** 变更审批通过：CHANGE_PENDING -> APPROVED，新版本自动生效 */
    void approveChange(String id);

    /** 变更驳回：CHANGE_PENDING -> REJECTED */
    void rejectChange(String id);
}
