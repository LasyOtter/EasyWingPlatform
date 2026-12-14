package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.client.BaseStyleTypeClient;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignVersion;
import com.easywing.platform.scm.design.entity.CostControl;
import com.easywing.platform.scm.design.entity.ItemTechData;
import com.easywing.platform.scm.design.entity.TechAttr;
import com.easywing.platform.scm.design.service.DesignService;
import com.easywing.platform.scm.design.service.DesignVersionService;
import com.easywing.platform.scm.design.service.CostControlService;
import com.easywing.platform.scm.design.service.ItemTechDataService;
import com.easywing.platform.scm.design.service.TechAttrService;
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

import java.util.List;
import java.util.Map;

/**
 * 设计管理 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/designs")
@Tag(name = "设计管理")
public class DesignController {

    private final DesignService service;
    private final DesignVersionService versionService;
    private final CostControlService costControlService;
    private final BaseStyleTypeClient styleTypeClient;
    private final TechAttrService techAttrService;
    private final ItemTechDataService itemTechDataService;

    public DesignController(DesignService service, DesignVersionService versionService,
                            CostControlService costControlService,
                            BaseStyleTypeClient styleTypeClient,
                            TechAttrService techAttrService,
                            ItemTechDataService itemTechDataService) {
        this.service = service;
        this.versionService = versionService;
        this.costControlService = costControlService;
        this.styleTypeClient = styleTypeClient;
        this.techAttrService = techAttrService;
        this.itemTechDataService = itemTechDataService;
    }

    @GetMapping
    @Operation(summary = "列表（分页，可按款式类型过滤，Task 22）")
    public Result<PageResult<Design>> list(PageQuery query,
                                           @RequestParam(required = false) String styleTypeId) {
        LambdaQueryWrapper<Design> wrapper = new LambdaQueryWrapper<>();
        if (styleTypeId != null && !styleTypeId.isBlank()) {
            wrapper.eq(Design::getStyleType1, styleTypeId);
        }
        wrapper.orderByDesc(Design::getCreateDate);
        Page<Design> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<Design> detail(@PathVariable String id) {
        Design entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计管理不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增（关联款式类型校验存在且启用，Task 22）")
    public Result<Design> create(@RequestBody Design entity) {
        checkStyleTypeEnabled(entity.getStyleType1());
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<Design> update(@PathVariable String id, @RequestBody Design entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计管理不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计管理不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布（草稿 -> 已发布）")
    public Result<Void> publish(@PathVariable String id) {
        service.publish(id);
        return Result.ok();
    }

    @PostMapping("/{id}/unpublish")
    @Operation(summary = "取消发布（已发布 -> 草稿）")
    public Result<Void> unpublish(@PathVariable String id) {
        service.unpublish(id);
        return Result.ok();
    }

    @PutMapping("/{id}/level")
    @Operation(summary = "修改级别（原 DesignSELevelEdit：二级/三级分类、SE级别、波段）")
    public Result<Void> editLevel(@PathVariable String id, @RequestBody LevelRequest req) {
        service.editLevel(id, req.styleType2(), req.styleType3(), req.sELevel(), req.bandId());
        return Result.ok();
    }

    /** 修改级别请求体 */
    record LevelRequest(String styleType2, String styleType3, String sELevel, String bandId) {}

    @GetMapping("/{id}/costs")
    @Operation(summary = "成本分析")
    public Result<List<CostControl>> costs(@PathVariable String id) {
        LambdaQueryWrapper<CostControl> q = new LambdaQueryWrapper<>();
        q.eq(CostControl::getDsId, id);
        return Result.ok(costControlService.list(q));
    }

    @PostMapping("/{id}/archive")
    @Operation(summary = "归档（归档原因必填）")
    public Result<Void> archive(@PathVariable String id, @RequestParam String reason) {
        service.archive(id, reason);
        return Result.ok();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "恢复归档（已归档 -> 草稿）")
    public Result<Void> restore(@PathVariable String id) {
        service.restore(id);
        return Result.ok();
    }

    @GetMapping("/{id}/versions")
    @Operation(summary = "版本时间线（新→旧）")
    public Result<List<DesignVersion>> versions(@PathVariable String id) {
        return Result.ok(versionService.listByDsId(id));
    }

    @PostMapping("/{id}/versions")
    @Operation(summary = "创建新版本快照（变更说明必填）")
    public Result<DesignVersion> createVersion(@PathVariable String id,
                                               @RequestBody CreateVersionRequest request) {
        return Result.ok(service.createVersion(id, request.changeDesc(), request.changeBy()));
    }

    @GetMapping("/{id}/versions/{versionId}")
    @Operation(summary = "版本快照详情")
    public Result<Design> versionSnapshot(@PathVariable String id,
                                          @PathVariable String versionId) {
        return Result.ok(service.getVersionSnapshot(versionId));
    }

    @PostMapping("/{id}/versions/{versionId}/rollback")
    @Operation(summary = "回滚到历史版本（原历史版本成为当前生效版本）")
    public Result<Void> rollback(@PathVariable String id,
                                 @PathVariable String versionId) {
        service.rollback(id, versionId);
        return Result.ok();
    }

    /** 校验款式类型存在且启用（Feign 查 base 服务；服务不可用时不阻断创建并降级放行） */
    private void checkStyleTypeEnabled(String styleTypeId) {
        if (styleTypeId == null || styleTypeId.isBlank()) {
            return;
        }
        try {
            Result<Object> remote = styleTypeClient.detail(styleTypeId);
            if (remote == null) {
                return;
            }
            if (!remote.isSuccess()) {
                throw new BizException(ErrorCode.INVALID_PARAMETER, "款式类型不存在: " + styleTypeId);
            }
            if (remote.getData() instanceof Map<?, ?> data
                    && Boolean.FALSE.equals(data.get("isEnabled"))) {
                throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "款式类型已停用，不可关联: " + styleTypeId);
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception ignored) {
            // base 服务不可用时降级放行，避免设计创建被基础资料故障阻断
        }
    }

    /** 创建版本请求 */
    record CreateVersionRequest(String changeDesc, String changeBy) {}

    @GetMapping("/{id}/processes")
    @Operation(summary = "工艺属性列表（Task 32）")
    public Result<List<TechAttr>> processes(@PathVariable String id) {
        checkDesignExists(id);
        return Result.ok(techAttrService.listByDsId(id));
    }

    @PostMapping("/{id}/processes")
    @Operation(summary = "新增工艺属性（关联设计必填）")
    public Result<TechAttr> createProcess(@PathVariable String id, @RequestBody TechAttr entity) {
        checkDesignExists(id);
        entity.setId(null);
        entity.setDsId(id);
        techAttrService.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}/processes/{processId}")
    @Operation(summary = "更新商品工艺明细（EXT_ItemTechData）")
    public Result<ItemTechData> updateProcessData(@PathVariable String id,
                                                  @PathVariable String processId,
                                                  @RequestBody ItemTechData entity) {
        checkDesignExists(id);
        if (itemTechDataService.getById(processId) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "工艺明细不存在: " + processId);
        }
        entity.setId(processId);
        itemTechDataService.updateById(entity);
        return Result.ok(entity);
    }

    /** 校验设计档案存在 */
    private void checkDesignExists(String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "设计管理不存在: " + id);
        }
    }
}
