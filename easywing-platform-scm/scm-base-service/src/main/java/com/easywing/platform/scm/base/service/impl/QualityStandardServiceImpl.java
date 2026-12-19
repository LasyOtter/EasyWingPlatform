package com.easywing.platform.scm.base.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.base.entity.QualityStandard;
import com.easywing.platform.scm.base.mapper.QualityStandardMapper;
import com.easywing.platform.scm.base.service.QualityStandardService;
import org.springframework.stereotype.Service;

/**
 * QualityStandard 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class QualityStandardServiceImpl extends ServiceImpl<QualityStandardMapper, QualityStandard>
        implements QualityStandardService {}
