package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.MemberOrganization;
import com.easywing.platform.scm.system.mapper.MemberOrganizationMapper;
import com.easywing.platform.scm.system.service.MemberOrganizationService;
import org.springframework.stereotype.Service;

/**
 * MemberOrganization 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MemberOrganizationServiceImpl extends ServiceImpl<MemberOrganizationMapper, MemberOrganization>
        implements MemberOrganizationService {}
