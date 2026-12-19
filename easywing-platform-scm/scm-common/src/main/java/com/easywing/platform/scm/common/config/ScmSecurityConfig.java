package com.easywing.platform.scm.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SCM 骨架期安全配置
 * <p>
 * 仅在 <code>easywing.security.enabled=false</code> 时生效（骨架阶段关闭 JWT 资源服务器自验，
 * 由网关 {@code JwtValidationFilter} 验签并注入 header，本配置提供「全部放行」过滤器链 +
 * 方法级安全，让 {@code @PreAuthorize("@authz.allow(...)")} 生效）。
 * <p>
 * {@link com.easywing.platform.scm.common.security.HeaderAuthenticationFilter} 负责将网关注入的
 * header 转为 SecurityContext 的 Authentication；{@link com.easywing.platform.scm.common.security.AuthzService}
 * 负责权限码/超管判定。
 * <p>
 * 后续开启 <code>easywing.security.enabled=true</code> 时，本配置自动失效，改由平台的
 * {@code OAuth2ResourceServerConfig} 接管（服务自验 JWT）；届时 method security 需另行启用。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Configuration
@EnableMethodSecurity(prePostEnabled = true)
@ConditionalOnProperty(prefix = "easywing.security", name = "enabled", havingValue = "false", matchIfMissing = false)
public class ScmSecurityConfig {

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SecurityFilterChain scmPermitAllFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
        return http.build();
    }
}
