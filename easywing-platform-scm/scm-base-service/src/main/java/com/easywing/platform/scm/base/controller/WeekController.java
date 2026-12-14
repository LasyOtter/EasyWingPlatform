package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.base.entity.Week;
import com.easywing.platform.scm.base.mapper.WeekMapper;
import com.easywing.platform.scm.base.service.WeekCalendarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

/**
 * Week 查询与生成控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/week")
@Tag(name = "BASE_Week查询")
@RequiredArgsConstructor
public class WeekController {

    private final WeekMapper mapper;
    private final WeekCalendarService weekCalendarService;

    @GetMapping
    @Operation(summary = "BASE_Week查询（分页，只读）")
    public Result<PageResult<Week>> list(PageQuery query) {
        Page<Week> page = mapper.selectPage(query.toPage(), null);
        return Result.ok(PageResult.of(page));
    }

    /**
     * 重新生成周数据（原 {@code BLL/BASE/Week.cs#InitWeekDate}）。
     * <p>整表清空重建，区间会自动归一到「起始月 1 日 ~ 结束月最后一天」。
     */
    @PostMapping("/rebuild")
    @Operation(summary = "重新生成 BASE_Week（区间自动归一到整月）")
    public Result<Map<String, Object>> rebuild(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beginDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        int rows = weekCalendarService.rebuild(beginDate, endDate);
        return Result.ok(Map.of("rows", rows));
    }

    @PostMapping("/ensure-year")
    @Operation(summary = "表为空时按年份补齐周数据")
    public Result<Map<String, Object>> ensureYear(@RequestParam int year) {
        int rows = weekCalendarService.ensureYear(year);
        return Result.ok(Map.of("rows", rows));
    }
}
