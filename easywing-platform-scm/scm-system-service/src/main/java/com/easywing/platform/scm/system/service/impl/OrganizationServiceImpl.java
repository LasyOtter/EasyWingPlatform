package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Organization;
import com.easywing.platform.scm.system.mapper.OrganizationMapper;
import com.easywing.platform.scm.system.service.OrganizationService;
import org.springframework.stereotype.Service;

/**
 * Organization 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OrganizationServiceImpl extends ServiceImpl<OrganizationMapper, Organization>
        implements OrganizationService {}
