package com.easywing.platform.scm.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 权限判定 Bean（SpEL 名称 {@code authz}）
 * <p>
 * 供 {@code @PreAuthorize("@authz.allow('system:user:create')")} 方法级鉴权调用。
 * <ul>
 *   <li>无 Authentication（裸跑联调/异步线程无 header）→ 返回 true 放行</li>
 *   <li>超管（authority 含 {@code ROLE_SUPER_ADMIN}）→ 返回 true 跳过细粒度鉴权</li>
 *   <li>权限码匹配（authority 含 perm）→ 返回 true</li>
 *   <li>否则返回 false，Spring Security 抛 AccessDeniedException（HTTP 403）</li>
 * </ul>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component("authz")
public class AuthzService {

    private static final String SUPER_ADMIN = "ROLE_SUPER_ADMIN";

    public boolean allow(String perm) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            // 裸跑/无请求上下文 → 放行
            return true;
        }
        if (authentication.getAuthorities() == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> SUPER_ADMIN.equals(a.getAuthority()) || perm.equals(a.getAuthority()));
    }
}
