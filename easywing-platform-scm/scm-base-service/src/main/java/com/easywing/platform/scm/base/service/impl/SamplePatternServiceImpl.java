package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.SamplePattern;
import com.easywing.platform.scm.base.mapper.SamplePatternMapper;
import com.easywing.platform.scm.base.service.SamplePatternService;
import org.springframework.stereotype.Service;

/**
 * SamplePattern 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SamplePatternServiceImpl extends ServiceImpl<SamplePatternMapper, SamplePattern>
        implements SamplePatternService {}
