package com.easywing.platform.scm.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.entity.MtrInfoView;
import com.easywing.platform.scm.inventory.mapper.MtrInfoViewMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * MtrInfoView 只读查询控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/mtr-infos")
@Tag(name = "V_MTR_MtrInfo物料综合查询")
@RequiredArgsConstructor
public class MtrInfoViewController {

    private final MtrInfoViewMapper mapper;

    @GetMapping
    @Operation(summary = "V_MTR_MtrInfo物料综合查询（分页，只读）")
    public Result<PageResult<MtrInfoView>> list(PageQuery query) {
        Page<MtrInfoView> page = mapper.selectPage(query.toPage(), null);
        return Result.ok(PageResult.of(page));
    }
}
