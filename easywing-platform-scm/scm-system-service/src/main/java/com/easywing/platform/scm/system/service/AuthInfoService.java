package com.easywing.platform.scm.system.service;

import com.easywing.platform.scm.system.dto.AuthInfoDTO;

/**
 * 认证信息服务
 * <p>
 * 供 auth 服务登录时按用户名聚合查询用户、角色、权限码。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface AuthInfoService {

    /**
     * 按用户名查认证信息
     *
     * @param username 登录账号
     * @return 认证信息；用户不存在或密码为空时返回 null
     */
    AuthInfoDTO getAuthInfo(String username);
}
