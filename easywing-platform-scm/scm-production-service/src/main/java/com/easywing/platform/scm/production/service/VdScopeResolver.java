package com.easywing.platform.scm.production.service;

import com.easywing.platform.core.constant.HttpHeaders;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.mapper.ProductionLookupMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 供应商数据范围解析器（移植自原 {@code Util/PetaPocoExt.Where_Vd}）
 * <p>
 * 原系统供应商门户的核心机制：登录用户若挂在某个供应商下
 * （{@code SYS_Member.VdId} 非空 → {@code IsVdUser=true}），
 * 该用户在任何供应商页面看到的都只能是**自己**的数据——
 * 实现方式是在数据层统一追加 {@code VdId = 当前用户VdId} 过滤。
 * <p>
 * 原系统例外（不加过滤）：超管（{@code IsSuper}）、
 * 以及拥有「全部权限」/「供应商页面」角色的内部用户。
 * 这里保持同一语义：超管放行，其余按 {@code VdId} 过滤。
 * <p>
 * <b>用户主数据已统一到平台 {@code sys_user}</b>（方案 A）：
 * 供应商绑定改读 {@code sys_user.scm_vd_id}，不再依赖 SCM 本地 {@code SYS_Member}。
 * 表名通过配置 {@code scm.user.table} 指定，默认 {@code maku_boot.sys_user}，
 * 便于在不同环境/单测中切换。
 * <p>
 * <b>安全要点</b>：供应商门户的写操作必须校验单据归属，
 * 否则可通过改 Id 越权操作他人单据（原系统靠页面隐藏达不到此效果）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Component
public class VdScopeResolver {

    private static final String SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    private static final String SUPER = "ROLE_SUPER";

    private final ProductionLookupMapper lookupMapper;
    /** 统一后的用户表（平台 sys_user），可配置以适配不同环境 */
    private final String userTable;

    public VdScopeResolver(
            ProductionLookupMapper lookupMapper, @Value("${scm.user.table:maku_boot.sys_user}") String userTable) {
        if (!userTable.matches("^[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)?$")) {
            throw new IllegalArgumentException("非法用户表名: " + userTable);
        }
        this.lookupMapper = lookupMapper;
        this.userTable = userTable;
    }

    /** 当前登录用户 Id（取自网关注入的 X-User-Id） */
    private String currentUserId() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        return request == null ? null : request.getHeader(HttpHeaders.X_USER_ID);
    }

    private boolean isSuper() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> SUPER_ADMIN.equals(a.getAuthority()) || SUPER.equals(a.getAuthority()));
    }

    /**
     * 解析当前用户绑定的供应商 Id。
     *
     * @return 供应商 Id；超管或无用户上下文时返回 {@code null}（不限制）
     */
    public String currentVdId() {
        if (isSuper()) {
            return null;
        }
        String userId = currentUserId();
        if (!StringUtils.hasText(userId)) {
            // 裸跑联调（无网关 header）不限制，与原系统「非供应商用户不过滤」一致
            return null;
        }
        List<String> vdIds = lookupMapper.selectUserVdId(userTable, userId);
        if (vdIds.isEmpty()) {
            return null;
        }
        String vdId = vdIds.get(0);
        return StringUtils.hasText(vdId) ? vdId : null;
    }

    /** 当前用户是否为供应商用户 */
    public boolean isVdUser() {
        return currentVdId() != null;
    }

    /**
     * 强制要求当前用户绑定供应商并返回其 VdId（供应商门户专属接口用）。
     */
    public String requireVdId() {
        String vdId = currentVdId();
        if (!StringUtils.hasText(vdId)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "当前账号未绑定供应商，无法访问供应商门户");
        }
        return vdId;
    }

    /**
     * 校验目标数据属于当前供应商（防按 Id 越权）。
     *
     * @param ownerVdId 单据所属供应商 Id
     */
    public void assertOwnedByCurrentVd(String ownerVdId) {
        String vdId = currentVdId();
        if (vdId == null) {
            return; // 超管/内部用户不限
        }
        if (!vdId.equals(ownerVdId)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "无权操作其他供应商的数据");
        }
    }
}
