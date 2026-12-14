package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easywing.platform.scm.system.dto.AuthInfoDTO;
import com.easywing.platform.scm.system.entity.Member;
import com.easywing.platform.scm.system.entity.MemberRole;
import com.easywing.platform.scm.system.entity.Permission;
import com.easywing.platform.scm.system.entity.Role;
import com.easywing.platform.scm.system.entity.RolePermission;
import com.easywing.platform.scm.system.mapper.MemberMapper;
import com.easywing.platform.scm.system.mapper.MemberRoleMapper;
import com.easywing.platform.scm.system.mapper.PermissionMapper;
import com.easywing.platform.scm.system.mapper.RoleMapper;
import com.easywing.platform.scm.system.mapper.RolePermissionMapper;
import com.easywing.platform.scm.system.service.AuthInfoService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 认证信息服务实现
 * <p>
 * 聚合查询：SYS_Member → SYS_MemberRole → SYS_Role（角色码）
 * → SYS_RolePermission → SYS_Permission（权限码，去重）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class AuthInfoServiceImpl implements AuthInfoService {

    private final MemberMapper memberMapper;
    private final MemberRoleMapper memberRoleMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    public AuthInfoServiceImpl(MemberMapper memberMapper,
                               MemberRoleMapper memberRoleMapper,
                               RoleMapper roleMapper,
                               RolePermissionMapper rolePermissionMapper,
                               PermissionMapper permissionMapper) {
        this.memberMapper = memberMapper;
        this.memberRoleMapper = memberRoleMapper;
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionMapper = permissionMapper;
    }

    @Override
    public AuthInfoDTO getAuthInfo(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }
        Member member = memberMapper.selectOne(
                new LambdaQueryWrapper<Member>().eq(Member::getUserName, username));
        if (member == null || !StringUtils.hasText(member.getPassword())) {
            return null;
        }

        // 角色码：MemberRole → Role.Name
        List<MemberRole> memberRoles = memberRoleMapper.selectList(
                new LambdaQueryWrapper<MemberRole>().eq(MemberRole::getUserId, member.getId()));
        List<Integer> roleIds = memberRoles.stream()
                .map(MemberRole::getRoleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<String> roles = new ArrayList<>();
        List<String> permissions = new ArrayList<>();
        if (!roleIds.isEmpty()) {
            roles = roleMapper.selectBatchIds(roleIds).stream()
                    .map(Role::getName)
                    .filter(StringUtils::hasText)
                    .distinct()
                    .toList();

            // 权限码：RolePermission → Permission.Code（去重）
            List<Integer> permissionIds = rolePermissionMapper.selectList(
                            new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds))
                    .stream()
                    .map(RolePermission::getPermissionId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (!permissionIds.isEmpty()) {
                permissions = permissionMapper.selectBatchIds(permissionIds).stream()
                        .map(Permission::getCode)
                        .filter(StringUtils::hasText)
                        .distinct()
                        .toList();
            }
        }

        AuthInfoDTO dto = new AuthInfoDTO();
        dto.setUserId(member.getId());
        dto.setUserName(member.getUserName());
        dto.setPassword(member.getPassword());
        dto.setFullName(member.getFullName());
        dto.setIsEnabled(member.getIsEnabled());
        dto.setIsSuper(member.getIsSuper());
        dto.setRoles(roles);
        dto.setPermissions(permissions);
        return dto;
    }
}
