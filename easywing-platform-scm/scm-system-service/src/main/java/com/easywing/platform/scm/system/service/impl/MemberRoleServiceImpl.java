package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.MemberRole;
import com.easywing.platform.scm.system.mapper.MemberRoleMapper;
import com.easywing.platform.scm.system.service.MemberRoleService;
import org.springframework.stereotype.Service;

/**
 * MemberRole 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MemberRoleServiceImpl extends ServiceImpl<MemberRoleMapper, MemberRole> implements MemberRoleService {
}
