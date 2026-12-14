package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.scm.system.entity.ProcessLog;
import com.easywing.platform.scm.system.mapper.ProcessLogMapper;
import com.easywing.platform.scm.system.service.ProcessLogService;
import org.springframework.stereotype.Service;

/**
 * ProcessLog 服务实现
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ProcessLogServiceImpl extends ServiceImpl<ProcessLogMapper, ProcessLog> implements ProcessLogService {
}
