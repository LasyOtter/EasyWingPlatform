package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.ItemTechTplHeader;
import com.easywing.platform.scm.design.entity.ItemTechTplLine;
import com.easywing.platform.scm.design.service.ItemTechTplHeaderService;
import com.easywing.platform.scm.design.service.ItemTechTplLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 工艺模板 控制器（原 {@code EXT/ItemTechTpl}，主从结构）
 * <p>头存品类与模板名，明细存工艺数据；列表回填品类描述便于维护。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/item-tech-tpl-headers")
@Tag(name = "工艺模板")
public class ItemTechTplHeaderController {

    private final ItemTechTplHeaderService service;
    private final ItemTechTplLineService lineService;
    private final JdbcTemplate jdbc;

    public ItemTechTplHeaderController(ItemTechTplHeaderService service,
                                       ItemTechTplLineService lineService,
                                       JdbcTemplate jdbc) {
        this.service = service;
        this.lineService = lineService;
        this.jdbc = jdbc;
    }

    @GetMapping
    @Operation(summary = "列表（分页，回填品类描述）")
    public Result<PageResult<Map<String, Object>>> list(PageQuery query,
                                                        @RequestParam(required = false) String styleTypeDataId) {
        StringBuilder sql = new StringBuilder("""
                SELECT h.HeadId AS headId, h.StyleTypeDataId AS styleTypeDataId,
                       h.TplName AS tplName, h.Remark AS remark,
                       s.StyleType AS styleType, s.StyleTypeDesc AS styleTypeDesc,
                       h.CreateBy AS createBy, h.CreateDate AS createDate,
                       (SELECT COUNT(1) FROM EXT_ItemTechTplLine l WHERE l.HeadId = h.HeadId) AS lineCount
                  FROM EXT_ItemTechTplHeader h
                  LEFT JOIN EXT_ItemStyleTypeData s ON s.Id = h.StyleTypeDataId
                 WHERE 1 = 1
                """);
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (StringUtils.hasText(styleTypeDataId)) {
            sql.append(" AND h.StyleTypeDataId = ?");
            args.add(styleTypeDataId.trim());
        }
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM (" + sql + ") t", Long.class, args.toArray());
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        java.util.List<Object> pageArgs = new java.util.ArrayList<>(args);
        pageArgs.add(pageSize);
        pageArgs.add((pageNum - 1) * pageSize);
        List<Map<String, Object>> rows = jdbc.queryForList(
                sql + " ORDER BY h.CreateDate DESC LIMIT ? OFFSET ?", pageArgs.toArray());
        return Result.ok(PageResult.of(rows, total == null ? 0L : total));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<ItemTechTplHeader> detail(@PathVariable String id) {
        ItemTechTplHeader e = service.getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工艺模板不存在: " + id);
        }
        return Result.ok(e);
    }

    @PostMapping
    @Operation(summary = "新增（品类须存在，同品类模板名唯一）")
    public Result<ItemTechTplHeader> create(@RequestBody ItemTechTplHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<ItemTechTplHeader> update(@PathVariable String id, @RequestBody ItemTechTplHeader entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工艺模板不存在: " + id);
        }
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除（级联删除明细）")
    public Result<Void> delete(@PathVariable String id) {
        service.removeById(id);
        return Result.ok();
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "模板明细（按排序值升序）")
    public Result<List<ItemTechTplLine>> lines(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工艺模板不存在: " + id);
        }
        return Result.ok(service.lines(id));
    }

    @PostMapping("/{id}/lines")
    @Operation(summary = "新增明细（同模板内工艺数据不可重复）")
    public Result<ItemTechTplLine> createLine(@PathVariable String id, @RequestBody ItemTechTplLine entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工艺模板不存在: " + id);
        }
        entity.setLineId(null);
        entity.setHeadId(id);
        lineService.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}/lines/{lineId}")
    @Operation(summary = "更新明细")
    public Result<ItemTechTplLine> updateLine(@PathVariable String id, @PathVariable String lineId,
                                              @RequestBody ItemTechTplLine entity) {
        ItemTechTplLine old = lineService.getById(lineId);
        if (old == null || !id.equals(old.getHeadId())) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "明细不存在: " + lineId);
        }
        entity.setLineId(lineId);
        entity.setHeadId(id);
        lineService.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}/lines/{lineId}")
    @Operation(summary = "删除明细")
    public Result<Void> deleteLine(@PathVariable String id, @PathVariable String lineId) {
        ItemTechTplLine old = lineService.getById(lineId);
        if (old == null || !id.equals(old.getHeadId())) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "明细不存在: " + lineId);
        }
        lineService.removeById(lineId);
        return Result.ok();
    }
}
