package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.WashIconCross;
import com.easywing.platform.scm.base.mapper.WashIconCrossMapper;
import com.easywing.platform.scm.base.service.WashIconCrossService;
import org.springframework.stereotype.Service;

/**
 * WashIconCross 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class WashIconCrossServiceImpl extends ServiceImpl<WashIconCrossMapper, WashIconCross>
        implements WashIconCrossService {}
