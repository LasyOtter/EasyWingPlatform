package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.Wash;
import com.easywing.platform.scm.base.mapper.WashMapper;
import com.easywing.platform.scm.base.service.WashService;
import org.springframework.stereotype.Service;

/**
 * Wash 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class WashServiceImpl extends ServiceImpl<WashMapper, Wash> implements WashService {
}
