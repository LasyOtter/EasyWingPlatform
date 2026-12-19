package com.easywing.platform.scm.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.system.entity.ReportSchedule;
import com.easywing.platform.scm.system.entity.ReportTemplate;
import java.util.List;
import java.util.Map;

/**
 * 报表模板中心 服务接口（扩展需求 8）
 * <p>
 * 模板 CRUD + 启停（字段配置完整方可启用，停用联动暂停任务）；
 * 定时任务 CRUD + 周期计算（一次性/日/周/月）+ 手工立即执行。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface ReportCenterService extends IService<ReportTemplate> {

    /** 模板状态 */
    String TPL_DRAFT = "DRAFT";

    String TPL_ENABLED = "ENABLED";
    String TPL_DISABLED = "DISABLED";
    /** 任务状态 */
    String SCH_ENABLED = "ENABLED";

    String SCH_DISABLED = "DISABLED";

    ReportTemplate saveTemplate(ReportTemplate t);

    ReportTemplate updateTemplate(ReportTemplate t);

    void deleteTemplate(String id);

    /** 启用模板：字段配置至少一个字段，否则拒绝 */
    void enableTemplate(String id);

    /** 停用模板：联动把关联任务置 DISABLED */
    void disableTemplate(String id);

    /** 可用字段（按数据源） */
    List<Map<String, String>> availableFields(String dataSource);

    ReportSchedule saveSchedule(ReportSchedule s);

    ReportSchedule updateSchedule(ReportSchedule s);

    void deleteSchedule(String id);

    void enableSchedule(String id);

    void disableSchedule(String id);

    /**
     * 立即执行一次：生成报表内容并推送，返回执行结果。
     *
     * @param id     任务 id
     * @param manual true=手工触发
     */
    Map<String, Object> triggerSchedule(String id, boolean manual);

    /** 扫描到期任务并执行（由调度器周期调用） */
    int runDueSchedules();

    /** 计算下次执行时间（供调度与测试复用） */
    java.time.LocalDateTime nextRun(String cycleType, String cycleConfig, java.time.LocalDateTime from);
}
