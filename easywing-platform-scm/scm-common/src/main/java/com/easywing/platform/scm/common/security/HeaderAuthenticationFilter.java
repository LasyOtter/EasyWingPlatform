package com.easywing.platform.scm.common.security;

import com.easywing.platform.core.constant.HttpHeaders;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 网关注入 header → SecurityContext 过滤器
 * <p>
 * 网关 {@code JwtValidationFilter} 验签后注入 {@code X-User-Id}/{@code X-Roles}/{@code X-Permissions}，
 * 本过滤器将其转为 Spring Security {@code Authentication} 放入 {@code SecurityContext}，
 * 供 {@code @PreAuthorize("@authz.allow(...)")} 方法级鉴权消费。
 * <p>
 * 无 {@code X-User-Id}（裸跑联调/异步线程/服务层自验 JWT 模式）时不建 Authentication，
 * 也不清除既有 SecurityContext（避免破坏 {@code easywing.security.enabled=true} 时
 * OAuth2ResourceServerConfig 建立的 JWT Authentication），由放行链兜底或 AuthzService 兼容放行。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class HeaderAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader(HttpHeaders.X_USER_ID);
        boolean created = false;
        if (StringUtils.hasText(userId)) {
            SecurityContextHolder.getContext().setAuthentication(buildAuthentication(userId, request));
            created = true;
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            if (created) {
                SecurityContextHolder.clearContext();
            }
        }
    }

    private UsernamePasswordAuthenticationToken buildAuthentication(String userId, HttpServletRequest request) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // 权限码 → authority（@PreAuthorize hasAuthority / authz.allow 匹配）
        String permissions = request.getHeader(HttpHeaders.X_PERMISSIONS);
        if (StringUtils.hasText(permissions)) {
            for (String p : permissions.split(",")) {
                String code = p.trim();
                if (StringUtils.hasText(code)) {
                    authorities.add(new SimpleGrantedAuthority(code));
                }
            }
        }
        // 角色 → ROLE_ 前缀 authority
        String roles = request.getHeader(HttpHeaders.X_ROLES);
        if (StringUtils.hasText(roles)) {
            for (String r : roles.split(",")) {
                String role = r.trim();
                if (StringUtils.hasText(role)) {
                    authorities.add(new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role));
                }
            }
        }
        return new UsernamePasswordAuthenticationToken(userId, null, authorities);
    }
}
