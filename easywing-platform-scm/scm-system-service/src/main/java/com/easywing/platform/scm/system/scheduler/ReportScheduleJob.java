package com.easywing.platform.scm.system.scheduler;

import com.easywing.platform.scm.system.service.ReportCenterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 报表定时任务调度器（扩展需求 8）
 * <p>
 * 每分钟扫描 `Rpt_Schedule`（Status=ENABLED 且 NextRunDate <= now）执行一次；
 * 目标表停用（模板 DISABLED）时跳过，不重复推送。分布式部署时需自行加分布式锁。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class ReportScheduleJob {

    private final ReportCenterService reportCenterService;

    public ReportScheduleJob(ReportCenterService reportCenterService) {
        this.reportCenterService = reportCenterService;
    }

    @Scheduled(
            fixedDelayString = "${scm.report.schedule-scan-ms:60000}",
            initialDelayString = "${scm.report.schedule-initial-delay-ms:30000}")
    public void scan() {
        try {
            int executed = reportCenterService.runDueSchedules();
            if (executed > 0) {
                log.info("[ReportSchedule] 本轮执行到期报表任务 {} 个", executed);
            }
        } catch (Exception e) {
            log.error("[ReportSchedule] 扫描到期任务失败", e);
        }
    }
}
