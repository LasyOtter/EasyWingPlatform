package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Role;
import com.easywing.platform.scm.system.mapper.RoleMapper;
import com.easywing.platform.scm.system.service.RoleService;
import org.springframework.stereotype.Service;

/**
 * 角色管理 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
}
