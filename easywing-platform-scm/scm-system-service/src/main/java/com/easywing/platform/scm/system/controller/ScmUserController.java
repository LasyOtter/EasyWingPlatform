package com.easywing.platform.scm.system.controller;

import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.service.ScmUserService;
import com.easywing.platform.scm.system.vo.ScmUserRow;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * SCM 用户管理（方案 A：账号统一到平台 sys_user）
 * <p>平台负责登录与角色；SCM 在此维护业务维度（供应商绑定、组织、品牌、设计师代号）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/scm-users")
@Tag(name = "SCM 用户（平台账号+SCM业务维度）")
public class ScmUserController {

    private final ScmUserService service;

    public ScmUserController(ScmUserService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "用户列表（平台账号 + SCM 业务维度）")
    public Result<PageResult<ScmUserRow>> list(PageQuery query,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String vdId) {
        return Result.ok(service.page(query, keyword, vdId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "用户详情")
    public Result<ScmUserRow> detail(@PathVariable Long id) {
        return Result.ok(service.detail(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新 SCM 业务维度（不改平台账号与密码）")
    public Result<ScmUserRow> update(@PathVariable Long id, @RequestBody ScmUserRow row) {
        row.setId(id);
        service.updateScmProfile(id, row);
        return Result.ok(service.detail(id));
    }
}
