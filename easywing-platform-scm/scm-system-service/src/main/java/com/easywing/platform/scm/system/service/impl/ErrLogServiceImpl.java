package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.ErrLog;
import com.easywing.platform.scm.system.mapper.ErrLogMapper;
import com.easywing.platform.scm.system.service.ErrLogService;
import org.springframework.stereotype.Service;

/**
 * ErrLog 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ErrLogServiceImpl extends ServiceImpl<ErrLogMapper, ErrLog> implements ErrLogService {
}
