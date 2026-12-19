package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.MemberAction;
import com.easywing.platform.scm.system.mapper.MemberActionMapper;
import com.easywing.platform.scm.system.service.MemberActionService;
import org.springframework.stereotype.Service;

/**
 * MemberAction 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class MemberActionServiceImpl extends ServiceImpl<MemberActionMapper, MemberAction>
        implements MemberActionService {}
