package com.easywing.platform.scm.production.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.production.mapper.ProductionLookupMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 双样衣复版工厂（原 {@code PDC/DoubleSampleDubVd}）。
 * <p>数据源 {@code WARN_Developmentprs} 按设计回填编号/年份/季节/波段与工厂简称；
 * 编辑只允许复版工厂1/2、分配人、分配日期、取回日期；删除即清空这五项（原 _Del 口径，不删行）。
 */
@RestController
@RequestMapping("/api/v1/double-sample-dub-vd")
@Tag(name = "双样衣复版工厂")
public class DoubleSampleDubVdController {

    private final ProductionLookupMapper lookupMapper;

    public DoubleSampleDubVdController(ProductionLookupMapper lookupMapper) {
        this.lookupMapper = lookupMapper;
    }

    @GetMapping
    @Operation(summary = "双样衣复版列表（按设计筛选，工厂简称回填）")
    public Result<PageResult<Map<String, Object>>> list(
            PageQuery query,
            @RequestParam(required = false) String designCode,
            @RequestParam(required = false) String dsId) {

        String designCodeFilter = StringUtils.hasText(designCode) ? designCode.trim() : null;
        String dsIdFilter = StringUtils.hasText(dsId) ? dsId.trim() : null;
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        long total = lookupMapper.countDoubleSampleDubVds(designCodeFilter, dsIdFilter);
        List<Map<String, Object>> rows =
                lookupMapper.selectDoubleSampleDubVds(designCodeFilter, dsIdFilter, pageSize, (pageNum - 1) * pageSize);
        return Result.ok(PageResult.of(rows, total));
    }

    /** 编辑请求体（原 _Edit 的五个可编辑字段） */
    public record EditRequest(
            String doubleSampleDubVdId,
            String doubleSampleDubVdId2,
            String allotUser,
            LocalDateTime allotDate,
            LocalDateTime takeBackDate) {}

    @PutMapping("/{id}")
    @Operation(summary = "编辑复版工厂与分配信息")
    public Result<Map<String, Object>> edit(@PathVariable String id, @RequestBody EditRequest req) {
        if (lookupMapper.countDevelopmentprsById(id) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到开发过程数据: " + id);
        }
        lookupMapper.updateDoubleSampleDubVd(
                req.doubleSampleDubVdId(),
                req.doubleSampleDubVdId2(),
                req.allotUser(),
                req.allotDate(),
                req.takeBackDate(),
                id);
        return Result.ok(Map.of("id", id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "清空复版工厂分配（不删除开发过程行）")
    public Result<Void> clear(@PathVariable String id) {
        if (lookupMapper.countDevelopmentprsById(id) == 0) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据: " + id);
        }
        lookupMapper.clearDoubleSampleDubVd(id);
        return Result.ok();
    }
}
