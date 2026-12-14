package com.easywing.platform.scm.system.controller;

import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.system.dto.AuthInfoDTO;
import com.easywing.platform.scm.system.dto.AuthInfoRequest;
import com.easywing.platform.scm.system.service.AuthInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证信息控制器（内部接口）
 * <p>
 * 路径前缀 {@code /internal/auth}，配合各服务 {@code server.servlet.context-path} 后实际为
 * {@code /system/internal/auth/info}。网关仅路由 {@code /<domain>/api/**}，
 * {@code /internal/**} 不经网关对外暴露，仅供 auth 服务经 Feign 直连本服务端口调用。
 * <p>
 * 该接口返回 password hash，仅供内部服务调用；生产环境须叠加内部 token 校验或网络隔离（JWT 当前全放行，暂未加）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/internal/auth")
@Tag(name = "认证信息（内部）")
public class AuthInfoController {

    private final AuthInfoService service;

    public AuthInfoController(AuthInfoService service) {
        this.service = service;
    }

    @PostMapping("/info")
    @Operation(summary = "按用户名查认证信息", description = "内部接口，供 auth 服务登录查库：返回用户、角色码、权限码")
    public Result<AuthInfoDTO> info(@RequestBody AuthInfoRequest request) {
        AuthInfoDTO dto = service.getAuthInfo(request.getUsername());
        // 用户不存在或密码为空时返回 data=null，由 auth 侧判 401
        return Result.ok(dto);
    }
}
