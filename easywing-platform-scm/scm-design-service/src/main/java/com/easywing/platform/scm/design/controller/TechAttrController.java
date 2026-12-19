package com.easywing.platform.scm.design.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.PageQuery;
import com.easywing.platform.scm.common.api.PageResult;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.design.entity.TechAttr;
import com.easywing.platform.scm.design.service.TechAttrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TechAttr 控制器
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/tech-attrs")
@Tag(name = "TechAttr")
public class TechAttrController {

    private final TechAttrService service;

    public TechAttrController(TechAttrService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "列表（分页）")
    public Result<PageResult<TechAttr>> list(PageQuery query) {
        LambdaQueryWrapper<TechAttr> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TechAttr::getCreateDate);
        Page<TechAttr> page = service.page(query.toPage(), wrapper);
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public Result<TechAttr> detail(@PathVariable String id) {
        TechAttr entity = service.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "TechAttr不存在: " + id);
        }
        return Result.ok(entity);
    }

    @PostMapping
    @Operation(summary = "新增")
    public Result<TechAttr> create(@RequestBody TechAttr entity) {
        entity.setId(null);
        service.save(entity);
        return Result.ok(entity);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public Result<TechAttr> update(@PathVariable String id, @RequestBody TechAttr entity) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "TechAttr不存在: " + id);
        }
        entity.setId(id);
        service.updateById(entity);
        return Result.ok(entity);
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "启停（启用直接生效；停用需主管审批通过后生效）")
    public Result<Map<String, Object>> setStatus(
            @PathVariable String id, @RequestBody(required = false) StatusRequest req) {
        boolean enabled = req == null || req.getEnabled() == null || req.getEnabled();
        String opinion = req == null ? null : req.getOpinion();
        String user = req == null ? null : req.getUser();
        return Result.ok(service.setEnabled(id, enabled, opinion, user));
    }

    /** 启停请求体 */
    public static class StatusRequest {
        private Boolean enabled;
        private String opinion;
        private String user;

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }

        public String getOpinion() {
            return opinion;
        }

        public void setOpinion(String opinion) {
            this.opinion = opinion;
        }

        public String getUser() {
            return user;
        }

        public void setUser(String user) {
            this.user = user;
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public Result<Void> delete(@PathVariable String id) {
        if (service.getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "TechAttr不存在: " + id);
        }
        service.removeById(id);
        return Result.ok();
    }
}
