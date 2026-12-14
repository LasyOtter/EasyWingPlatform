package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Holiday;
import com.easywing.platform.scm.system.mapper.HolidayMapper;
import com.easywing.platform.scm.system.service.HolidayService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holiday 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class HolidayServiceImpl extends ServiceImpl<HolidayMapper, Holiday> implements HolidayService {

    private final JdbcTemplate jdbcTemplate;

    public HolidayServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncYear(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        Map<String, Holiday> existing = new HashMap<>();
        for (Holiday h : lambdaQuery()
                .ge(Holiday::getHolidayDate, start.atStartOfDay())
                .le(Holiday::getHolidayDate, end.atTime(LocalTime.MAX))
                .list()) {
            if (h.getHolidayDate() != null) {
                existing.put(h.getHolidayDate().toLocalDate().toString(), h);
            }
        }

        int rows = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            boolean weekend = d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
            int changeType = weekend ? 0 : 1;
            String key = d.toString();
            Holiday cur = existing.get(key);
            if (cur == null) {
                jdbcTemplate.update("""
                        INSERT INTO SYS_Holiday (HolidayDate, HolidayName, ChangeType, Eid, CreateBy, CreateDate)
                        VALUES (?, ?, ?, 0, 'system', ?)
                        """, LocalDateTime.of(d, LocalTime.MIN), weekend ? "周末" : "工作日", changeType,
                        LocalDateTime.now());
                rows++;
            } else if (cur.getChangeType() == null || cur.getChangeType() != changeType) {
                jdbcTemplate.update("""
                        UPDATE SYS_Holiday SET ChangeType = ?, ModifyBy = 'system', ModifyDate = ?
                         WHERE Id = ?
                        """, changeType, LocalDateTime.now(), cur.getId());
                rows++;
            }
        }
        return rows;
    }
}
