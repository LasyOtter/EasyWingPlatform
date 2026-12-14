package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.Parameter;
import com.easywing.platform.scm.system.mapper.ParameterMapper;
import com.easywing.platform.scm.system.service.ParameterService;
import org.springframework.stereotype.Service;

/**
 * Parameter 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ParameterServiceImpl extends ServiceImpl<ParameterMapper, Parameter> implements ParameterService {
}
