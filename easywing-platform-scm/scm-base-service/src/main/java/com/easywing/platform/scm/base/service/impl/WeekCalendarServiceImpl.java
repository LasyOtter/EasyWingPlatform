package com.easywing.platform.scm.base.service.impl;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.base.entity.Week;
import com.easywing.platform.scm.base.mapper.WeekMapper;
import com.easywing.platform.scm.base.service.WeekCalendarService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 日历周表生成 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class WeekCalendarServiceImpl implements WeekCalendarService {

    private final WeekMapper mapper;

    public WeekCalendarServiceImpl(WeekMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int rebuild(LocalDate beginDate, LocalDate endDate) {
        if (beginDate == null || endDate == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "起始日期与结束日期必填");
        }
        if (endDate.isBefore(beginDate)) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "结束日期不得早于起始日期");
        }
        // 原系统：beginDate 归一到当月 1 日，endDate 归一到当月最后一天
        LocalDate start = beginDate.withDayOfMonth(1);
        LocalDate end = endDate.withDayOfMonth(YearMonth.from(endDate).lengthOfMonth());

        List<Week> weeks = build(start, end);
        mapper.delete(null);
        for (Week w : weeks) {
            mapper.insert(w);
        }
        return weeks.size();
    }

    @Override
    public int ensureYear(int year) {
        Long count = mapper.selectCount(null);
        if (count != null && count > 0) {
            return 0;
        }
        return rebuild(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    /** 逐日推进生成周行（严格对应原 InitWeekDate 的状态机） */
    private List<Week> build(LocalDate start, LocalDate end) {
        List<Week> out = new ArrayList<>();
        int weekIndex = 1;
        int dayNum = 1;
        LocalDate weekBegin = start;
        LocalDate cursor = start;

        while (!cursor.isAfter(end)) {
            // 每月 1 日：重置为第 1 周，从 1 日开周
            if (cursor.getDayOfMonth() == 1) {
                weekIndex = 1;
                dayNum = 1;
                weekBegin = cursor;
            }
            // 周一：开启新的一周
            if (cursor.getDayOfWeek() == DayOfWeek.MONDAY) {
                weekBegin = cursor;
                dayNum = 1;
            }
            boolean lastDayOfMonth =
                    cursor.getDayOfMonth() == YearMonth.from(cursor).lengthOfMonth();
            // 周日或月末：结束当前周
            if (cursor.getDayOfWeek() == DayOfWeek.SUNDAY || lastDayOfMonth) {
                Week w = new Week();
                w.setBeginDate(LocalDateTime.of(weekBegin, LocalTime.MIN));
                // 注意：不能写成 23:59:59.997 —— MySQL DATETIME(0) 会把它四舍五入到次日 00:00，
                // 导致周区间跨天（原 SQL Server datetime 精度约 3ms，不存在该问题）
                w.setEndDate(LocalDateTime.of(cursor, LocalTime.of(23, 59, 59)));
                w.setWeekIndex(weekIndex);
                w.setWeekMonth(weekBegin.getMonthValue());
                w.setWeekYear(weekBegin.getYear());
                w.setWeekName("第" + weekIndex + "周");
                w.setWeekName2(cursor.getMonthValue() + "月第" + weekIndex + "周");
                w.setDayNum(dayNum);
                out.add(w);
                weekIndex++;
                dayNum = 0;
            }
            dayNum++;
            cursor = cursor.plusDays(1);
        }
        return out;
    }
}
