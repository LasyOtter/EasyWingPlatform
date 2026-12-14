package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ReportSchedule 实体
 * <p>报表定时任务（扩展需求 8）。须关联已启用模板；接收人必填。
 *
 * 对应表 <code>Rpt_Schedule</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("Rpt_Schedule")
public class ReportSchedule extends ScmBaseEntity {

    /**
     * 任务名称
     */
    @TableField("ScheduleName")
    private String scheduleName;

    /**
     * 关联模板（Rpt_Template.Id）
     */
    @TableField("TemplateId")
    private String templateId;

    /**
     * 周期类型：ONCE/DAILY/WEEKLY/MONTHLY
     */
    @TableField("CycleType")
    private String cycleType;

    /**
     * 周期配置 JSON（时刻/星期/月内日）
     */
    @TableField("CycleConfig")
    private String cycleConfig;

    /**
     * 接收人（邮件地址/账号，逗号分隔）
     */
    @TableField("Receiver")
    private String receiver;

    /**
     * 发送方式：EMAIL/SMS/WECHAT/DINGTALK/STATION
     */
    @TableField("SendType")
    private String sendType;

    /**
     * 状态：ENABLED/DISABLED
     */
    @TableField("Status")
    private String status;

    /**
     * 上次执行时间
     */
    @TableField("LastRunDate")
    private LocalDateTime lastRunDate;

    /**
     * 下次执行时间
     */
    @TableField("NextRunDate")
    private LocalDateTime nextRunDate;

}
