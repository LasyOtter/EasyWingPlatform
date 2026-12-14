package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.PageMenu;
import com.easywing.platform.scm.system.service.PageMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * PageMenu 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/page-menus")
@Tag(name = "PageMenu")
public class PageMenuController {

    private final PageMenuService service;

    public PageMenuController(PageMenuService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<PageMenu>> list(PageQuery query) {
        LambdaQueryWrapper<PageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PageMenu::getId);
        Page<PageMenu> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<PageMenu> detail(@PathVariable Integer id) {
        PageMenu entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "PageMenu不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    @PreAuthorize("@authz.allow('system:menu:create')")
    public Result<PageMenu> create(@RequestBody PageMenu entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    @PreAuthorize("@authz.allow('system:menu:update')")
    public Result<PageMenu> update(@PathVariable Integer id, @RequestBody PageMenu entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "PageMenu不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    @PreAuthorize("@authz.allow('system:menu:delete')")
    public Result<Void> delete(@PathVariable Integer id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "PageMenu不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    /**
     * 重建菜单搜索名称（原 {@code Admin3/SysFun/ComUtils} 的 updatemenuquerykeyword）。
     * <p>原系统为每个菜单生成「一级/二级/三级」全路径名称写入 {@code QueryKeyword}，
     * 供顶部菜单搜索使用。这里按当前父子关系重算一遍。
     */
    @PostMapping("/rebuild-query-keyword")
    @Operation(summary = "重建菜单搜索名称（全路径）")
    public Result<java.util.Map<String, Object>> rebuildQueryKeyword() {
        java.util.List<com.easywing.platform.scm.system.entity.PageMenu> all = service.list();
        java.util.Map<Integer, com.easywing.platform.scm.system.entity.PageMenu> byId = new java.util.HashMap<>();
        for (com.easywing.platform.scm.system.entity.PageMenu m : all) {
            byId.put(m.getId(), m);
        }
        int updated = 0;
        for (com.easywing.platform.scm.system.entity.PageMenu m : all) {
            java.util.Deque<String> names = new java.util.ArrayDeque<>();
            com.easywing.platform.scm.system.entity.PageMenu cur = m;
            int guard = 0;
            while (cur != null && guard++ < 10) {
                if (org.springframework.util.StringUtils.hasText(cur.getName())) {
                    names.addFirst(cur.getName().trim());
                }
                Integer pid = cur.getParentId();
                cur = (pid == null || pid == 0) ? null : byId.get(pid);
            }
            String keyword = String.join("/", names);
            if (!keyword.equals(m.getQueryKeyword())) {
                m.setQueryKeyword(keyword);
                service.updateById(m);
                updated++;
            }
        }
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("total", all.size());
        out.put("updated", updated);
        return Result.ok(out);
    }
}
