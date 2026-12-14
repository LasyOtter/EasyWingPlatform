package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Permission;
import com.easywing.platform.scm.system.mapper.PermissionMapper;
import com.easywing.platform.scm.system.service.PermissionService;
import org.springframework.stereotype.Service;

/**
 * Permission 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {
}
