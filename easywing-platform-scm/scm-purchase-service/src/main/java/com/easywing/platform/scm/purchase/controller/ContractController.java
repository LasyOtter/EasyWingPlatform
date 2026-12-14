package com.easywing.platform.scm.purchase.controller;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.FinanceAccountClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 合同管理 控制器（Task 49）
 * <p>
 * 合同数据源 FNC_AccountHeader 属 scm-finance-service（/api/v1/accounts 已实现
 * sign/terminate 本地状态机），本控制器为采购侧访问层，Feign 透传财务服务。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/purchase/contracts")
@Tag(name = "合同管理")
public class ContractController {

    private final FinanceAccountClient accountClient;

    public ContractController(FinanceAccountClient accountClient) {
        this.accountClient = accountClient;
    }

    @GetMapping
    @Operation(summary = "合同列表（Feign 透传 FNC_AccountHeader）")
    public Result<Object> list() {
        return passThrough(accountClient.list(null), "合同列表查询失败");
    }

    @GetMapping("/{id}")
    @Operation(summary = "合同详情（Feign 透传 FNC_AccountHeader）")
    public Result<Object> detail(@PathVariable String id) {
        return passThrough(accountClient.detail(id), "合同详情查询失败");
    }

    @PostMapping
    @Operation(summary = "新建合同（Feign 透传 FNC_AccountHeader）")
    public Result<Object> create(@RequestBody Map<String, Object> entity) {
        return passThrough(accountClient.create(entity), "合同创建失败");
    }

    @PostMapping("/{id}/sign")
    @Operation(summary = "签订（Feign 透传财务侧状态机）")
    public Result<Object> sign(@PathVariable String id) {
        return passThrough(accountClient.sign(id, null), "合同签订失败");
    }

    @PostMapping("/{id}/terminate")
    @Operation(summary = "终止（Feign 透传财务侧状态机）")
    public Result<Object> terminate(@PathVariable String id, @RequestBody ReasonRequest request) {
        return passThrough(accountClient.terminate(id, request.reason()), "合同终止失败");
    }

    /** 透传远端结果，失败转业务异常 */
    private Result<Object> passThrough(Result<Object> remote, String failMsg) {
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, failMsg + ": " + remote.getMessage());
        }
        return remote;
    }

    /** 终止原因请求体 */
    record ReasonRequest(String reason) {}
}
