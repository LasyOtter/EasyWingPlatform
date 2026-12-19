package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.client.SystemNoticeClient;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignTask;
import com.easywing.platform.scm.design.mapper.DesignMapper;
import com.easywing.platform.scm.design.mapper.DesignTaskMapper;
import com.easywing.platform.scm.design.service.DesignTaskService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 设计协同任务 服务实现（Task 30）
 * <p>
 * 任务指派（责任人/截止时间/优先级必填）+ 状态闭环
 * PENDING（待处理）→ PROCESSING（处理中）→ COMPLETED（已完成）；
 * 指派时经系统服务向责任人发站内通知（降级不阻断）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignTaskServiceImpl extends ServiceImpl<DesignTaskMapper, DesignTask> implements DesignTaskService {

    /** 任务状态 */
    public static final String STATUS_PENDING = "PENDING";

    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";

    /** 合法优先级 */
    private static final Set<String> PRIORITIES = Set.of("HIGH", "MEDIUM", "LOW");

    private final DesignMapper designMapper;
    private final SystemNoticeClient noticeClient;

    public DesignTaskServiceImpl(DesignMapper designMapper, SystemNoticeClient noticeClient) {
        this.designMapper = designMapper;
        this.noticeClient = noticeClient;
    }

    @Override
    public List<DesignTask> listByDsId(String dsId) {
        if (!StringUtils.hasText(dsId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计档案(DsId)必填");
        }
        return list(new LambdaQueryWrapper<DesignTask>()
                .eq(DesignTask::getDsId, dsId)
                .orderByDesc(DesignTask::getCreateDate));
    }

    @Override
    public boolean save(DesignTask entity) {
        if (!StringUtils.hasText(entity.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "设计档案(DsId)必填");
        }
        if (!StringUtils.hasText(entity.getTaskName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "任务名称必填");
        }
        if (!StringUtils.hasText(entity.getAssignee())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "责任人必填");
        }
        if (entity.getDueDate() == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "截止时间必填");
        }
        if (StringUtils.hasText(entity.getPriority()) && !PRIORITIES.contains(entity.getPriority())) {
            throw new BizException(ErrorCode.INVALID_PARAMETER, "优先级仅支持 HIGH/MEDIUM/LOW: " + entity.getPriority());
        }
        if (!StringUtils.hasText(entity.getStatus())) {
            entity.setStatus(STATUS_PENDING);
        }
        boolean saved = super.save(entity);
        notifyAssignee(entity);
        return saved;
    }

    @Override
    public void updateStatus(String id, String status) {
        DesignTask exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "协同任务不存在: " + id);
        }
        if (!Set.of(STATUS_PENDING, STATUS_PROCESSING, STATUS_COMPLETED).contains(status)) {
            throw new BizException(ErrorCode.INVALID_PARAMETER, "任务状态仅支持 PENDING/PROCESSING/COMPLETED: " + status);
        }
        // 单向流转：待处理 → 处理中 → 已完成；已完成任务不可再流转
        if (STATUS_COMPLETED.equals(exist.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成任务不可再流转");
        }
        if (STATUS_PENDING.equals(status) || status.equals(exist.getStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "任务状态仅可向后流转（PENDING→PROCESSING→COMPLETED）");
        }
        lambdaUpdate()
                .eq(DesignTask::getId, id)
                .set(DesignTask::getStatus, status)
                .set(STATUS_COMPLETED.equals(status), DesignTask::getCompleteDate, LocalDateTime.now())
                .update();
    }

    /** 指派任务触发责任人站内通知（失败降级，不阻断任务创建） */
    private void notifyAssignee(DesignTask entity) {
        String designCode = entity.getDsId();
        Design design = designMapper.selectById(entity.getDsId());
        if (design != null && StringUtils.hasText(design.getDesignCode())) {
            designCode = design.getDesignCode();
        }
        try {
            Result<Object> created = noticeClient.create(Map.of(
                    "noticeTitle", "设计协同任务指派",
                    "noticeContent",
                            "您被指派设计[" + designCode + "]的协同任务："
                                    + entity.getTaskName() + "，截止 "
                                    + entity.getDueDate() + "，优先级 "
                                    + (entity.getPriority() == null ? "-" : entity.getPriority()),
                    "publishBy", "system"));
            if (created != null
                    && created.isSuccess()
                    && created.getData() instanceof Map<?, ?> data
                    && data.get("id") != null) {
                noticeClient.publish(data.get("id"));
            }
        } catch (Exception ignored) {
            // 通知服务不可用时降级：仅落任务记录，不阻断指派
        }
    }
}
