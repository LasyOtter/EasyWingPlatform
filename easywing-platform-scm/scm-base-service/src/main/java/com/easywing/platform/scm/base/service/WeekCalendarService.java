package com.easywing.platform.scm.base.service;

import java.time.LocalDate;

/**
 * 日历周表生成服务（移植自原系统 {@code BLL/BASE/Week.cs#InitWeekDate}）
 * <p>
 * 原系统 {@code BASE_Week} 由后台按区间初始化，新系统此前只有只读查询，
 * 导致 {@code BASE_Week} 为空、依赖它分组的「在途报表(周)」等报表永远查不出数据。
 * <p>
 * 原口径（逐条保留）：
 * <ol>
 *   <li>区间起点归一到当月 1 日 00:00:00，终点归一到当月最后一天 23:59:59.999</li>
 *   <li>每月 1 日重置为第 1 周，并从 1 日开周</li>
 *   <li>遇到周一开启新周</li>
 *   <li>遇到周日或当月最后一天，结束当前周</li>
 *   <li>{@code WeekMonth}/{@code WeekYear} 取「周起始日」的月与年</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface WeekCalendarService {

    /**
     * 重新生成指定区间的周数据（先清空整表，与原 {@code InitWeekDate} 一致）。
     *
     * @param beginDate 起始日期（会归一到当月 1 日）
     * @param endDate   结束日期（会归一到当月最后一天）
     * @return 生成的周行数
     */
    int rebuild(LocalDate beginDate, LocalDate endDate);

    /**
     * 按年份补齐（1 月 1 日 ~ 12 月 31 日）。表为空时供报表自动兜底。
     *
     * @return 生成的周行数
     */
    int ensureYear(int year);
}
