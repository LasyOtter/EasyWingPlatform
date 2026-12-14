package com.easywing.platform.scm.system.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 认证信息 DTO
 * <p>
 * 供 auth 服务登录时查库使用，聚合用户基本信息 + 角色码 + 权限码。
 * 内部接口（{@code /internal/auth/info}），不经网关对外暴露。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class AuthInfoDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 登录账号
     */
    private String userName;

    /**
     * 密码（BCrypt hash），仅供 auth 验密
     */
    private String password;

    /**
     * 姓名
     */
    private String fullName;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 是否超管
     */
    private Boolean isSuper;

    /**
     * 角色码列表（SYS_Role.Name）
     */
    private List<String> roles;

    /**
     * 权限码列表（SYS_Permission.Code，去重）
     */
    private List<String> permissions;
}
