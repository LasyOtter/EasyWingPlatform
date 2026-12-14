package com.easywing.platform.scm.base.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.base.entity.OmsBaseDateCycle;
import com.easywing.platform.scm.base.mapper.OmsBaseDateCycleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * OmsBaseDateCycle 只读查询控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/base-date-cycles")
@Tag(name = "OMS_BaseDateCycle日期周期")
@RequiredArgsConstructor
public class OmsBaseDateCycleController {

    private final OmsBaseDateCycleMapper mapper;

    @GetMapping
    @Operation(summary = "OMS_BaseDateCycle日期周期（分页，只读）")
    public Result<PageResult<OmsBaseDateCycle>> list(PageQuery query) {
        Page<OmsBaseDateCycle> page = mapper.selectPage(query.toPage(), null);
        return Result.ok(PageResult.of(page));
    }
}
