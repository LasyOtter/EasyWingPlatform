package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.base.entity.YearWeek;
import com.easywing.platform.scm.base.mapper.YearWeekMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * YearWeek 只读查询控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/yearweek")
@Tag(name = "BASE_YearWeek查询")
@RequiredArgsConstructor
public class YearWeekController {

    private final YearWeekMapper mapper;

    @GetMapping
    @Operation(summary = "BASE_YearWeek查询（分页，只读）")
    public Result<PageResult<YearWeek>> list(PageQuery query) {
        Page<YearWeek> page = mapper.selectPage(query.toPage(), null);
        return Result.ok(PageResult.of(page));
    }
}
