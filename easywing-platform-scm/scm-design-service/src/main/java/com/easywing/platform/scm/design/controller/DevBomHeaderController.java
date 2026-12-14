package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.BomCostHeader;
import com.easywing.platform.scm.design.entity.BomMtrOutCheck;
import com.easywing.platform.scm.design.entity.DevBomHeader;
import com.easywing.platform.scm.design.entity.DevBomLine;
import com.easywing.platform.scm.design.entity.DevBomVersion;
import com.easywing.platform.scm.design.service.BomCostHeaderService;
import com.easywing.platform.scm.design.service.BomMtrOutCheckService;
import com.easywing.platform.scm.design.service.DevBomHeaderService;
import com.easywing.platform.scm.design.service.DevBomLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * BOM管理 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/boms")
@Tag(name = "BOM管理")
public class DevBomHeaderController {

    private final DevBomHeaderService service;
    private final DevBomLineService lineService;
    private final BomMtrOutCheckService bomMtrOutCheckService;
    private final BomCostHeaderService bomCostHeaderService;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public DevBomHeaderController(DevBomHeaderService service, DevBomLineService lineService,
                                  BomMtrOutCheckService bomMtrOutCheckService,
                                  BomCostHeaderService bomCostHeaderService,
                                  org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.service = service;
        this.lineService = lineService;
        this.bomMtrOutCheckService = bomMtrOutCheckService;
        this.bomCostHeaderService = bomCostHeaderService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<DevBomHeader>> list(PageQuery query) {
        LambdaQueryWrapper<DevBomHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DevBomHeader::getCreateDate);
        Page<DevBomHeader> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<DevBomHeader> detail(@PathVariable String id) {
        DevBomHeader entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        return Result.ok(entity);
    }

    @GetMapping("/{id}/lines")
    @Operation(summary = "BOM 行明细")
    public Result<List<DevBomLine>> lines(@PathVariable String id) {
        LambdaQueryWrapper<DevBomLine> q = new LambdaQueryWrapper<>();
        q.eq(DevBomLine::getHeadId, id).orderByAsc(DevBomLine::getCreateDate);
        return Result.ok(lineService.list(q));
    }

    @GetMapping("/{id}/impact")
    @Operation(summary = "影响分析（下游物料出库校验）")
    public Result<List<BomMtrOutCheck>> impact(@PathVariable String id) {
        List<String> lineIds = lineService.list(
                        new LambdaQueryWrapper<DevBomLine>().eq(DevBomLine::getHeadId, id))
                .stream().map(DevBomLine::getLineId).toList();
        if (lineIds.isEmpty()) {
            return Result.ok(List.of());
        }
        LambdaQueryWrapper<BomMtrOutCheck> q = new LambdaQueryWrapper<>();
        q.in(BomMtrOutCheck::getDevBomLineId, lineIds);
        return Result.ok(bomMtrOutCheckService.list(q));
    }

    @GetMapping("/{id}/costs")
    @Operation(summary = "BOM 成本")
    public Result<List<BomCostHeader>> costs(@PathVariable String id) {
        LambdaQueryWrapper<BomCostHeader> q = new LambdaQueryWrapper<>();
        q.eq(BomCostHeader::getBomHeadId, id);
        return Result.ok(bomCostHeaderService.list(q));
    }

    /**
     * 开发BOM打印数据（原 {@code Print_MtrReport}、{@code Print_DevMtrReport}、{@code /rpt/dsdevbom/bom}）。
     * <p>返回抬头 + 明细（含物料编码/名称/单位/供应商/用量/损耗）+ 成本，前端据此渲染打印页。
     */
    @GetMapping("/{id}/print-data")
    @Operation(summary = "开发BOM打印数据（抬头+明细+成本）")
    public Result<java.util.Map<String, Object>> printData(@PathVariable String id) {
        DevBomHeader head = service.getById(id);
        if (head == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "BOM不存在: " + id);
        }
        java.util.List<java.util.Map<String, Object>> lines = jdbcTemplate.queryForList("""
                SELECT dl.LineId AS lineId, dl.MtrCatagory AS mtrCatagory,
                       dl.UsePart AS usePart, dl.UseNum AS useNum, dl.ItemUseNum AS itemUseNum,
                       dl.Wastage AS wastage, dl.IsEnabled AS isEnabled,
                       mtr.MtrCode AS itemCode, mtr.MtrName AS itemName, mtr.MtrUnit AS mtrUnit,
                       mc.ItemName AS colorName, mv.VdColorCode AS vdColorCode,
                       v.VdShortName AS vdShortName,
                       p.ItemPrice AS itemPrice, p.TaxPoint AS taxPoint
                  FROM DS_DevBomLine dl
                  LEFT JOIN MTR_MaterielCode mc ON mc.Id = dl.MtrCodeId
                  LEFT JOIN MTR_Materiel mtr ON mtr.Id = mc.MtrId
                  LEFT JOIN MTR_VdMateriel mv ON mv.Id = dl.VdMtrId
                  LEFT JOIN VD_Vendor v ON v.Id = mv.VdId
                  LEFT JOIN CST_VdMtrPrice p ON p.VdMtrId = dl.VdMtrId
                       AND p.PriceStatus = 1
                       AND DATE(NOW()) BETWEEN DATE(p.StartDate) AND DATE(p.EndDate)
                 WHERE dl.HeadId = ?
                 ORDER BY dl.MtrCatagory, dl.UsePart
                """, id);
        java.util.List<BomCostHeader> costs = bomCostHeaderService.list(
                new LambdaQueryWrapper<BomCostHeader>().eq(BomCostHeader::getBomHeadId, id));
        java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("head", head);
        out.put("lines", lines);
        out.put("costs", costs);
        return Result.ok(out);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<DevBomHeader> create(@RequestBody DevBomHeader entity) {
        entity.setHeadId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<DevBomHeader> update(@PathVariable String id, @RequestBody DevBomHeader entity) {
        entity.setHeadId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交（编制中 -> 已提交）")
    public Result<Void> submit(@PathVariable String id) {
        service.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/effect")
    @Operation(summary = "生效（已提交 -> 已生效）")
    public Result<Void> effect(@PathVariable String id) {
        service.effect(id);
        return Result.ok();
    }

    @PostMapping("/{id}/void")
    @Operation(summary = "作废")
    public Result<Void> voidBom(@PathVariable String id) {
        service.voidBom(id);
        return Result.ok();
    }

    @GetMapping("/{id}/versions")
    @Operation(summary = "BOM 版本列表（新→旧）")
    public Result<List<DevBomVersion>> versions(@PathVariable String id) {
        return Result.ok(service.listVersions(id));
    }

    @PostMapping("/{id}/versions")
    @Operation(summary = "创建新版本（仅已生效 BOM，变更原因必填）")
    public Result<DevBomVersion> newVersion(@PathVariable String id,
                                            @RequestBody VersionRequest request) {
        return Result.ok(service.newVersion(id, request.reason()));
    }

    @PostMapping("/versions/{versionId}/submit")
    @Operation(summary = "提交版本审批（草稿/已驳回 -> 审批中）")
    public Result<Void> submitVersion(@PathVariable String versionId) {
        service.submitVersion(versionId);
        return Result.ok();
    }

    @PostMapping("/versions/{versionId}/effect")
    @Operation(summary = "版本生效（审批中 -> 生效，旧版本转历史）")
    public Result<Void> effectVersion(@PathVariable String versionId) {
        service.effectVersion(versionId);
        return Result.ok();
    }

    @PostMapping("/versions/{versionId}/reject")
    @Operation(summary = "版本驳回（审批中 -> 已驳回）")
    public Result<Void> rejectVersion(@PathVariable String versionId) {
        service.rejectVersion(versionId);
        return Result.ok();
    }

    @PostMapping("/{id}/copy")
    @Operation(summary = "BOM复制（目标设计必选，用量按比例缩放）")
    public Result<DevBomHeader> copy(@PathVariable String id,
                                     @RequestBody CopyRequest request) {
        return Result.ok(service.copy(id, request.targetDsId(), request.scale()));
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "发起变更（仅已生效/已驳回 BOM，变更原因必填）")
    public Result<Void> applyChange(@PathVariable String id,
                                    @RequestBody VersionRequest request) {
        service.applyChange(id, request.reason());
        return Result.ok();
    }

    @PostMapping("/{id}/approve-change")
    @Operation(summary = "变更审批通过（新版本自动生效）")
    public Result<Void> approveChange(@PathVariable String id) {
        service.approveChange(id);
        return Result.ok();
    }

    @PostMapping("/{id}/reject-change")
    @Operation(summary = "变更驳回（退回编辑）")
    public Result<Void> rejectChange(@PathVariable String id) {
        service.rejectChange(id);
        return Result.ok();
    }

    /** 版本/变更请求体 */
    record VersionRequest(String reason) {}

    /** BOM复制请求体 */
    record CopyRequest(String targetDsId, Double scale) {}
}
