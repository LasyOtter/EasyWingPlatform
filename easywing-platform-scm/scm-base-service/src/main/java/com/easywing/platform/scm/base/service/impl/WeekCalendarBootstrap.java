package com.easywing.platform.scm.base.service.impl;

import com.easywing.platform.scm.base.service.WeekCalendarService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 启动时补齐日历周数据
 * <p>
 * {@code BASE_Week} 是「在途报表(周)」等报表的分组依据，空表会让这些报表永远无数据。
 * 原系统在后台按区间初始化；新系统此前缺这一步，这里在服务启动时兜底：
 * 启动时生成「当前年 - 1」到「当前年 + 1」三年周数据（整表重建，与原系统语义一致）。
 * <p>
 * 可通过 {@code POST /api/v1/week/rebuild} 手工重建。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class WeekCalendarBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(WeekCalendarBootstrap.class);

    private final WeekCalendarService weekCalendarService;

    public WeekCalendarBootstrap(WeekCalendarService weekCalendarService) {
        this.weekCalendarService = weekCalendarService;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            int year = LocalDate.now().getYear();
            // 报表常查近三年，空表时一次补齐，避免跨年查询落空
            int rows = weekCalendarService.rebuild(
                    LocalDate.of(year - 1, 1, 1), LocalDate.of(year + 1, 12, 31));
            log.info("BASE_Week 已初始化 {}-{} 年周数据，共 {} 行", year - 1, year + 1, rows);
        } catch (Exception ex) {
            // 启动兜底失败不应阻断服务（报表页会给出明确空结果）
            log.warn("BASE_Week 初始化失败：{}", ex.getMessage());
        }
    }
}
