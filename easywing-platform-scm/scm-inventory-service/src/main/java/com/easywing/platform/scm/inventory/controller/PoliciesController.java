package com.easywing.platform.scm.inventory.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.inventory.client.SystemConfigClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存策略配置 控制器（Task 69 库存侧访问层）
 * <p>
 * 配置数据源 Sys_Config 属 scm-system-service，本控制器 Feign 透传系统服务
 * （key 对应配置 paraCode，值写入 paraValue）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/inventory/policies")
@Tag(name = "库存策略")
public class PoliciesController {

    private final SystemConfigClient configClient;

    public PoliciesController(SystemConfigClient configClient) {
        this.configClient = configClient;
    }

    @GetMapping
    @Operation(summary = "策略配置列表（Feign 透传 Sys_Config）")
    public Result<Object> list() {
        return passThrough(configClient.list(), "策略配置查询失败");
    }

    @PutMapping("/{key}")
    @Operation(summary = "更新配置（Feign 透传 Sys_Config）")
    public Result<Object> update(@PathVariable String key, @RequestBody Map<String, Object> value) {
        return passThrough(
                configClient.update(key, Map.of("paraValue", value == null ? "" : value.get("value"))), "策略配置更新失败");
    }

    /** 透传远端结果，失败转业务异常 */
    private Result<Object> passThrough(Result<Object> remote, String failMsg) {
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, failMsg + ": " + remote.getMessage());
        }
        return remote;
    }
}
