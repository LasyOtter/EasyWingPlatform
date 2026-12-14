package com.easywing.platform.scm.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.entity.MenuVisitLog;
import com.easywing.platform.scm.system.service.MenuVisitLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * MenuVisitLog 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/menu-visit-logs")
@Tag(name = "MenuVisitLog")
public class MenuVisitLogController {

    private final MenuVisitLogService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public MenuVisitLogController(MenuVisitLogService service,
                                  org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<MenuVisitLog>> list(PageQuery query) {
        LambdaQueryWrapper<MenuVisitLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(MenuVisitLog::getId);
        Page<MenuVisitLog> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<MenuVisitLog> detail(@PathVariable Integer id) {
        MenuVisitLog entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "MenuVisitLog不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<MenuVisitLog> create(@RequestBody MenuVisitLog entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<MenuVisitLog> update(@PathVariable Integer id, @RequestBody MenuVisitLog entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "MenuVisitLog不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable Integer id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "MenuVisitLog不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    /**
     * 菜单访问汇总（原 {@code Admin3/Monitor/MenuVisitSum_Data}）。
     * <p>原系统按 groupBy 切换「按菜单/按人员/按部门/按供应商」分组，
     * 每组输出：访问次数、访问人数、访问菜单数、人均访问次数、访问天数。
     * 这里保留同一套指标，分组字段由 groupBy 决定。
     */
    @GetMapping("/summary")
    @Operation(summary = "菜单访问汇总（groupBy=menu/user/dept，或空=整体）")
    public Result<java.util.List<java.util.Map<String, Object>>> summary(
            @RequestParam(required = false) String groupBy,
            @RequestParam(required = false) String beginDate,
            @RequestParam(required = false) String endDate) {
        String groupCol;
        String groupAlias;
        if ("menu".equalsIgnoreCase(groupBy)) {
            groupCol = "MenuName";
            groupAlias = "menuName";
        } else if ("user".equalsIgnoreCase(groupBy)) {
            groupCol = "UserName";
            groupAlias = "userName";
        } else {
            groupCol = null;
            groupAlias = null;
        }
        String select = groupCol == null
                ? "'' AS groupKey"
                : "IFNULL(" + groupCol + ", '') AS " + groupAlias;
        String sql = "SELECT " + select + ",\n"
                + "       COUNT(*) AS recCount,\n"
                + "       COUNT(DISTINCT UserId) AS userCount,\n"
                + "       COUNT(DISTINCT MenuId) AS menuCount,\n"
                + "       ROUND(COUNT(*) / NULLIF(COUNT(DISTINCT UserId),0), 2) AS countAvg,\n"
                + "       COUNT(DISTINCT DATE(CreatedOn)) AS visitDay\n"
                + "  FROM SYS_MenuVisitLog\n"
                + " WHERE (:beginDate IS NULL OR CreatedOn >= :beginDate)\n"
                + "   AND (:endDate IS NULL OR CreatedOn < :endDate)\n"
                + (groupCol == null ? "" : " GROUP BY " + groupCol + " ORDER BY recCount DESC");
        org.springframework.jdbc.core.namedparam.MapSqlParameterSource src =
                new org.springframework.jdbc.core.namedparam.MapSqlParameterSource();
        src.addValue("beginDate", beginDate);
        src.addValue("endDate", endDate);
        return Result.ok(new org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate(jdbcTemplate)
                .queryForList(sql, src));
    }
}
