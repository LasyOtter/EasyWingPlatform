package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设计协同任务 实体
 * <p>
 * 对应表 <code>DS_DesignTask</code>（Task 30 设计协同，scm-schema.sql 已建表）。
 * 指派到设计档案上的协同任务：责任人、截止时间、优先级，状态闭环
 * PENDING（待处理）→ PROCESSING（处理中）→ COMPLETED（已完成）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignTask")
public class DesignTask extends ScmBaseEntity {

    /**
     * 设计档案Id（DS_Design.Id）
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 任务名称
     */
    @TableField("TaskName")
    private String taskName;

    /**
     * 责任人编码
     */
    @TableField("Assignee")
    private String assignee;

    /**
     * 责任人名称
     */
    @TableField("AssigneeName")
    private String assigneeName;

    /**
     * 截止时间
     */
    @TableField("DueDate")
    private LocalDateTime dueDate;

    /**
     * 优先级（HIGH/MEDIUM/LOW）
     */
    @TableField("Priority")
    private String priority;

    /**
     * 任务状态（PENDING/PROCESSING/COMPLETED）
     */
    @TableField("Status")
    private String status;

    /**
     * 完成时间
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

}
