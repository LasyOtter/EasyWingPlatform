package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Org;
import com.easywing.platform.scm.system.mapper.OrgMapper;
import com.easywing.platform.scm.system.service.OrgService;
import org.springframework.stereotype.Service;

/**
 * Org 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class OrgServiceImpl extends ServiceImpl<OrgMapper, Org> implements OrgService {
}
