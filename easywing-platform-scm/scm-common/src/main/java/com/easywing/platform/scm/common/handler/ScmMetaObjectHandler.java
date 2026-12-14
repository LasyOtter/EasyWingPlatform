package com.easywing.platform.scm.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.easywing.platform.core.constant.HttpHeaders;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * SCM 审计字段自动填充处理器
 * <p>
 * 替代平台默认的 {@code AuditMetaObjectHandler}（蛇形 create_time 等），
 * 按 SCM 文档的 PascalCase 审计字段填充 CreateBy/CreateDate/ModifyBy/ModifyDate。
 * <p>
 * 启用方式：各服务在 application.yaml 中设置 <code>easywing.data.audit-enabled: false</code>
 * 关闭平台默认处理器，本处理器以 {@code @Component} 形式被扫描注册。
 * <p>
 * 当前用户取值优先级：
 * <ol>
 *   <li>SecurityContextHolder 的 Jwt principal（生产 {@code easywing.security.enabled=true} 开 JWT resource server 时）</li>
 *   <li>网关注入的 X-User-Id / X-Username header（生产关 JWT 走网关，或联调手动加 header）</li>
 *   <li>{@code "system"} 兜底（联调裸跑 / 异步线程 / 定时任务无请求上下文）</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class ScmMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUserId();
        this.strictInsertFill(metaObject, "createBy", String.class, currentUser);
        this.strictInsertFill(metaObject, "createDate", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "modifyBy", String.class, currentUser);
        this.strictInsertFill(metaObject, "modifyDate", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "modifyBy", String.class, getCurrentUserId());
        this.strictUpdateFill(metaObject, "modifyDate", LocalDateTime.class, LocalDateTime.now());
    }

    /**
     * 获取当前用户标识
     * <p>
     * 三级优先：JWT principal → 网关 header → "system" 兜底。详见类注释。
     *
     * @return 当前用户标识
     */
    protected String getCurrentUserId() {
        // ① SecurityContextHolder 的 Jwt principal（生产 easywing.security.enabled=true 时）
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
                String sub = jwt.getSubject();
                if (StringUtils.hasText(sub)) return sub;
            }
        } catch (Throwable ignored) {
        }
        // ② 网关注入的 header（生产关 JWT 走网关 / 联调手动加 header）
        try {
            Object attrs = RequestContextHolder.getRequestAttributes();
            if (attrs instanceof ServletRequestAttributes attr) {
                HttpServletRequest req = attr.getRequest();
                String uid = req.getHeader(HttpHeaders.X_USER_ID);
                if (StringUtils.hasText(uid)) return uid;
                String uname = req.getHeader(HttpHeaders.X_USERNAME);
                if (StringUtils.hasText(uname)) return uname;
            }
        } catch (Throwable ignored) {
        }
        // ③ 兜底（联调裸跑 / 异步线程 / 定时任务无请求上下文）
        return "system";
    }
}
