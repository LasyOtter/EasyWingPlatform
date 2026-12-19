package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.RolePermission;
import com.easywing.platform.scm.system.mapper.RolePermissionMapper;
import com.easywing.platform.scm.system.service.RolePermissionService;
import org.springframework.stereotype.Service;

/**
 * RolePermission 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class RolePermissionServiceImpl extends ServiceImpl<RolePermissionMapper, RolePermission>
        implements RolePermissionService {}
