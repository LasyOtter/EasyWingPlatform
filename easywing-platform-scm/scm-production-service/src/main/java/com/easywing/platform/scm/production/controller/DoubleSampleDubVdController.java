package com.easywing.platform.scm.production.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 双样衣复版工厂（原 {@code PDC/DoubleSampleDubVd}）。
 * <p>数据源 {@code WARN_Developmentprs} 按设计回填编号/年份/季节/波段与工厂简称；
 * 编辑只允许复版工厂1/2、分配人、分配日期、取回日期；删除即清空这五项（原 _Del 口径，不删行）。
 */
@RestController
@RequestMapping("/api/v1/double-sample-dub-vd")
@Tag(name = "双样衣复版工厂")
public class DoubleSampleDubVdController {

    private final JdbcTemplate jdbc;

    public DoubleSampleDubVdController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    @Operation(summary = "双样衣复版列表（按设计筛选，工厂简称回填）")
    public Result<PageResult<Map<String, Object>>> list(
            PageQuery query,
            @RequestParam(required = false) String designCode,
            @RequestParam(required = false) String dsId) {

        StringBuilder sql = new StringBuilder("""
                SELECT wd.Id AS id, wd.DsId AS dsId,
                       ds.DesignCode AS designCode, ds.DesignYear AS designYear,
                       ds.DesignSeason AS designSeason, ds.Band AS band,
                       wd.DoubleSampleDubVdId AS doubleSampleDubVdId,
                       wd.DoubleSampleDubVdId2 AS doubleSampleDubVdId2,
                       v1.VdShortName AS vdShortName,
                       v2.VdShortName AS vdShortName2,
                       wd.AllotUser AS allotUser, wd.AllotDate AS allotDate,
                       wd.TakeBackDate AS takeBackDate,
                       wd.EmSubmitDate AS emSubmitDate,
                       wd.DubCompleteDate AS dubCompleteDate,
                       wd.IsDoubleSample AS isDoubleSample,
                       wd.CreateDate AS createDate
                  FROM Warn_Developmentprs wd
                  LEFT JOIN DS_Design ds ON ds.Id = wd.DsId
                  LEFT JOIN VD_Vendor v1 ON v1.Id = wd.DoubleSampleDubVdId
                  LEFT JOIN VD_Vendor v2 ON v2.Id = wd.DoubleSampleDubVdId2
                 WHERE 1 = 1
                """);
        List<Object> args = new ArrayList<>();
        if (StringUtils.hasText(designCode)) { sql.append(" AND ds.DesignCode = ?"); args.add(designCode.trim()); }
        if (StringUtils.hasText(dsId)) { sql.append(" AND wd.DsId = ?"); args.add(dsId.trim()); }

        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM (" + sql + ") t", Long.class, args.toArray());
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(pageSize);
        pageArgs.add((pageNum - 1) * pageSize);
        List<Map<String, Object>> rows = jdbc.queryForList(
                sql + " ORDER BY wd.CreateDate DESC LIMIT ? OFFSET ?", pageArgs.toArray());
        return Result.ok(PageResult.of(rows, total == null ? 0L : total));
    }

    /** 编辑请求体（原 _Edit 的五个可编辑字段） */
    public record EditRequest(String doubleSampleDubVdId, String doubleSampleDubVdId2,
                              String allotUser, LocalDateTime allotDate, LocalDateTime takeBackDate) {}

    @PutMapping("/{id}")
    @Operation(summary = "编辑复版工厂与分配信息")
    public Result<Map<String, Object>> edit(@PathVariable String id, @RequestBody EditRequest req) {
        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM Warn_Developmentprs WHERE Id = ?", Integer.class, id);
        if (exists == null || exists == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到开发过程数据: " + id);
        }
        jdbc.update("""
                UPDATE Warn_Developmentprs
                   SET DoubleSampleDubVdId = ?, DoubleSampleDubVdId2 = ?, AllotUser = ?,
                       AllotDate = ?, TakeBackDate = ?
                 WHERE Id = ?
                """, req.doubleSampleDubVdId(), req.doubleSampleDubVdId2(), req.allotUser(),
                req.allotDate(), req.takeBackDate(), id);
        return Result.ok(Map.of("id", id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "清空复版工厂分配（不删除开发过程行）")
    public Result<Void> clear(@PathVariable String id) {
        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM Warn_Developmentprs WHERE Id = ?", Integer.class, id);
        if (exists == null || exists == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据: " + id);
        }
        jdbc.update("""
                UPDATE Warn_Developmentprs
                   SET DoubleSampleDubVdId = NULL, DoubleSampleDubVdId2 = NULL,
                       AllotUser = NULL, AllotDate = NULL, TakeBackDate = NULL
                 WHERE Id = ?
                """, id);
        return Result.ok();
    }
}
